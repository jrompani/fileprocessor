package com.kinetic.filesprocessorkinetic.strategy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.kinetic.filesprocessorkinetic.config.ProcessingProperties;
import com.kinetic.filesprocessorkinetic.domain.ActivityLogEntity;
import com.kinetic.filesprocessorkinetic.domain.ProcessEntity;
import com.kinetic.filesprocessorkinetic.domain.ProcessResultEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.ActivityType;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import com.kinetic.filesprocessorkinetic.dto.StartProcessRequest;
import com.kinetic.filesprocessorkinetic.exception.ProcessNotFoundException;
import com.kinetic.filesprocessorkinetic.repository.ActivityLogRepository;
import com.kinetic.filesprocessorkinetic.repository.ProcessRepository;
import com.kinetic.filesprocessorkinetic.repository.ProcessResultRepository;
import com.kinetic.filesprocessorkinetic.state.StateFactory;
import com.kinetic.filesprocessorkinetic.state.ProcessState;
import com.kinetic.filesprocessorkinetic.strategy.FileProcessor;
import com.kinetic.filesprocessorkinetic.strategy.FileProcessorFactory;

@Service
public class ProcessAsyncExecutor {

    private static final Logger log = LoggerFactory.getLogger(ProcessAsyncExecutor.class);

    private final ProcessRepository processRepository;
    private final ProcessResultRepository resultRepository;
    private final ActivityLogRepository activityLogRepository;
    private final FileProcessorFactory processorFactory;
    private final ProcessingProperties processingProperties;
    private final StateFactory stateFactory;
    
    // Mapa para rastrear threads activos por processId
    private final Map<UUID, Thread> activeThreads = new ConcurrentHashMap<>();

    public ProcessAsyncExecutor(
            ProcessRepository processRepository,
            ProcessResultRepository resultRepository,
            ActivityLogRepository activityLogRepository,
            FileProcessorFactory processorFactory,
            ProcessingProperties processingProperties,
            StateFactory stateFactory
    ) {
        this.processRepository = processRepository;
        this.resultRepository = resultRepository;
        this.activityLogRepository = activityLogRepository;
        this.processorFactory = processorFactory;
        this.processingProperties = processingProperties;
        this.stateFactory = stateFactory;
    }

    @Async
    public void execute(UUID processId, StartProcessRequest request) {
        log.info("Starting async execution for process: {}", processId);

        ProcessEntity process = processRepository.findById(processId)
                .orElseThrow(() -> {
                    log.error("Process not found: {}", processId);
                    return new ProcessNotFoundException(processId);
                });

        // Registrar el thread principal para poder interrumpirlo
        activeThreads.put(processId, Thread.currentThread());
        log.debug("Registered thread {} for process {}", Thread.currentThread().getName(), processId);

        try {
            log.info("📝 Changing process {} status: {} -> {}", 
                    processId, process.getStatus(), ProcessStatus.RUNNING);
            
            // Actualizar estado a RUNNING de forma atómica
            processRepository.updateStatus(processId, ProcessStatus.RUNNING);
            log.info("💾 Process {} status persisted to database: {} | Workers starting...", 
                    processId, ProcessStatus.RUNNING);

            FileProcessor processor =
                    processorFactory.getProcessor(request.fileType());

            // Listar todos los archivos a procesar
            List<Path> files;
            try (var stream = Files.list(Path.of(request.inputFolder()))) {
                files = stream.filter(Files::isRegularFile).toList();
            }
            log.info("Found {} files to process for process {}", files.size(), processId);

            if (files.isEmpty()) {
                log.warn("No files found to process for process {}", processId);
                processRepository.updateStatusAndFinishedAt(
                        processId,
                        ProcessStatus.COMPLETED,
                        Instant.now()
                );
                log(processId, ActivityType.PROCESS_COMPLETED, "No files to process");
                return;
            }

            // Actualizar totalFiles de forma atómica
            processRepository.updateTotalFiles(processId, files.size());

            int numWorkers = processingProperties.getNumberOfWorkers();
            log.info("Initializing {} workers for process {}", numWorkers, processId);

            // Cola thread-safe para coordinar archivos entre workers
            BlockingQueue<Path> fileQueue = new LinkedBlockingQueue<>(files);

            // Contador atómico para archivos procesados (compartido entre workers)
            AtomicInteger processedCount = new AtomicInteger(0);

            // ExecutorService para workers paralelos
            ExecutorService executorService = Executors.newFixedThreadPool(numWorkers);
            CountDownLatch latch = new CountDownLatch(numWorkers);
            
            log.info("🔧 Created thread pool with {} workers for {} files", numWorkers, files.size());

            // Lanzar múltiples workers
            for (int i = 0; i < numWorkers; i++) {
                final int workerId = i + 1;
                executorService.submit(() -> {
                    try {
                        processFiles(
                                processId,
                                fileQueue,
                                processor,
                                processedCount,
                                files.size(),
                                workerId
                        );
                    } finally {
                        latch.countDown();
                        log.debug("⬇️  [Worker #{}] Countdown: {} workers remaining", 
                                workerId, latch.getCount());
                    }
                });
            }

            // Esperar a que todos los workers terminen
            log.info("⏳ Waiting for all {} workers to complete...", numWorkers);
            latch.await();
            log.info("🎉 All {} workers completed for process {}", numWorkers, processId);
            executorService.shutdown();

            // Verificar estado final (puede haber sido detenido)
            ProcessStatus finalStatus = processRepository.findStatusById(processId);
            log.info("🔍 Checking final status for process {}: {}", processId, finalStatus);

            if (finalStatus == ProcessStatus.RUNNING) {
                // Usar el patrón State para completar el proceso
                ProcessState currentState = stateFactory.createState(finalStatus);
                currentState.complete(process);
                log(processId, ActivityType.PROCESS_COMPLETED, 
                    "Completed by " + numWorkers + " workers");
            } else {
                log.info("⚠️  Process {} finished with status: {} (not changed to COMPLETED)", 
                        processId, finalStatus);
            }

        } catch (InterruptedException ex) {
            // Thread interrumpido - detención solicitada
            log.warn("🛑 Process {} was interrupted", processId);
            Thread.currentThread().interrupt();
            
            log.info("📝 Changing process {} status to {} due to interruption", 
                    processId, ProcessStatus.STOPPED);
            processRepository.updateStatus(processId, ProcessStatus.STOPPED);
            log.info("💾 Process {} status persisted to database: {} | Reason: Thread interrupted", 
                    processId, ProcessStatus.STOPPED);
            log(processId, ActivityType.PROCESS_STOPPED, "Stopped by interruption");
        } catch (Exception ex) {
            // Usar el patrón State para marcar como fallido
            log.error("❌ Error processing files for process {}", processId, ex);
            ProcessStatus currentStatus = processRepository.findStatusById(processId);
            ProcessState currentState = stateFactory.createState(currentStatus);
            currentState.fail(process, ex.getMessage());
            log(processId, ActivityType.PROCESS_FAILED, ex.getMessage());
        } finally {
            // Limpiar el thread del mapa
            activeThreads.remove(processId);
            log.debug("Removed thread tracking for process {}", processId);
        }
    }

    /**
     * Worker que procesa archivos de la cola compartida
     */
    private void processFiles(
            UUID processId,
            BlockingQueue<Path> fileQueue,
            FileProcessor processor,
            AtomicInteger processedCount,
            int totalFiles,
            int workerId
    ) {
        log.info("🚀 [Worker #{}] Started for process {}", workerId, processId);
        log(processId, ActivityType.PROCESS_STARTED, "Worker #" + workerId + " started");
        
        int filesProcessedByThisWorker = 0;
        long workerStartTime = System.currentTimeMillis();

        while (true) {
            // Verificar si el proceso fue detenido
            ProcessStatus currentStatus = processRepository.findStatusById(processId);
            if (currentStatus == ProcessStatus.STOPPED || currentStatus == ProcessStatus.PAUSED) {
                log.warn("⏸️  [Worker #{}] Stopping due to status: {}", workerId, currentStatus);
                log(processId, ActivityType.PROCESS_STOPPED,
                        "Worker #" + workerId + " stopped");
                break;
            }

            // Intentar tomar un archivo de la cola (non-blocking)
            Path file = fileQueue.poll();

            if (file == null) {
                // No hay más archivos, este worker termina
                long workerDuration = System.currentTimeMillis() - workerStartTime;
                log.info("✅ [Worker #{}] Finished - Processed {} files in {}ms", 
                        workerId, filesProcessedByThisWorker, workerDuration);
                log(processId, ActivityType.PROCESS_COMPLETED,
                        "Worker #" + workerId + " finished - no more files");
                break;
            }

            try {
                // Log cuando el worker toma un archivo
                log.info("📄 [Worker #{}] Picked file: {} from queue (remaining: ~{})", 
                        workerId, file.getFileName(), fileQueue.size());
                
                long fileStartTime = System.currentTimeMillis();
                
                // Procesar archivo
                ProcessResultEntity result = processor.process(file);
                result.setProcessId(processId);
                resultRepository.save(result);
                
                long fileProcessingTime = System.currentTimeMillis() - fileStartTime;
                filesProcessedByThisWorker++;

                // Incrementar contador atómicamente
                int processed = processedCount.incrementAndGet();
                int progress = (processed * 100) / totalFiles;

                // Actualización atómica del progreso
                log.debug("💾 Updating progress for process {}: {}/{} files ({}%)", 
                        processId, processed, totalFiles, progress);
                processRepository.updateProgress(processId, processed, progress);
                
                // Log detallado del resultado
                log.info("✔️  [Worker #{}] Completed: {} in {}ms | Progress: {}/{} ({}%) | Words: {}, Lines: {}", 
                        workerId, file.getFileName(), fileProcessingTime, 
                        processed, totalFiles, progress,
                        result.getTotalWords(), result.getTotalLines());

                log(processId, ActivityType.PROCESS_STARTED,
                        String.format("Worker #%d processed: %s [%d/%d]",
                                workerId, file.getFileName(), processed, totalFiles));

                // Delay configurable entre archivos
                if (processingProperties.getFileProcessingDelayMs() > 0) {
                    log.debug("⏳ [Worker #{}] Sleeping {}ms before next file", 
                            workerId, processingProperties.getFileProcessingDelayMs());
                    Thread.sleep(processingProperties.getFileProcessingDelayMs());
                }

            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                log.warn("🛑 [Worker #{}] Interrupted - stopping gracefully", workerId);
                log(processId, ActivityType.PROCESS_STOPPED,
                        "Worker #" + workerId + " interrupted");
                break;
            } catch (Exception ex) {
                // Error procesando archivo individual - continuar con el siguiente
                log.error("❌ [Worker #{}] Error processing {}: {}", 
                        workerId, file.getFileName(), ex.getMessage());
                log(processId, ActivityType.PROCESS_FAILED,
                        "Worker #" + workerId + " error processing " +
                                file.getFileName() + ": " + ex.getMessage());
            }
        }
    }

    /**
     * Interrumpe el thread que está ejecutando el proceso
     * @param processId ID del proceso a interrumpir
     * @return true si se encontró y se interrumpió el thread, false si no hay thread activo
     */
    public boolean interruptProcess(UUID processId) {
        Thread thread = activeThreads.get(processId);
        if (thread != null && thread.isAlive()) {
            log.info("Interrupting thread for process: {}", processId);
            thread.interrupt();
            return true;
        }
        log.debug("No active thread found to interrupt for process: {}", processId);
        return false;
    }

    private void log(UUID processId, ActivityType type, String message) {
        activityLogRepository.save(
                ActivityLogEntity.of(processId, type, message)
        );
    }
}
