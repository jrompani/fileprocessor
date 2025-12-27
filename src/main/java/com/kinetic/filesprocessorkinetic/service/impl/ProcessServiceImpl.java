package com.kinetic.filesprocessorkinetic.service.impl;

import com.kinetic.filesprocessorkinetic.domain.ProcessEntity;
import com.kinetic.filesprocessorkinetic.domain.ProcessResultEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import com.kinetic.filesprocessorkinetic.dto.*;
import com.kinetic.filesprocessorkinetic.exception.ProcessNotFoundException;
import com.kinetic.filesprocessorkinetic.repository.ProcessRepository;
import com.kinetic.filesprocessorkinetic.repository.ProcessResultRepository;
import com.kinetic.filesprocessorkinetic.service.ProcessService;
import com.kinetic.filesprocessorkinetic.state.ProcessState;
import com.kinetic.filesprocessorkinetic.state.StateFactory;
import com.kinetic.filesprocessorkinetic.strategy.ProcessAsyncExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProcessServiceImpl implements ProcessService {

    private static final Logger log = LoggerFactory.getLogger(ProcessServiceImpl.class);

    private final ProcessRepository processRepository;
    private final ProcessResultRepository resultRepository;
    private final ProcessAsyncExecutor asyncExecutor;
    private final StateFactory stateFactory;

    public ProcessServiceImpl(
            ProcessRepository processRepository,
            ProcessResultRepository resultRepository,
            ProcessAsyncExecutor asyncExecutor,
            StateFactory stateFactory
    ) {
        this.processRepository = processRepository;
        this.resultRepository = resultRepository;
        this.asyncExecutor = asyncExecutor;
        this.stateFactory = stateFactory;
    }

    @Override
    public StartProcessResponse start(StartProcessRequest request) {
        log.info("🚀 Starting new process for fileType: {}, inputFolder: {}", 
                request.fileType(), request.inputFolder());

        ProcessEntity process = new ProcessEntity();
        process.setStatus(ProcessStatus.PENDING);
        process.setFileType(request.fileType());
        process.setInputFolder(request.inputFolder());
        process.setStartedAt(Instant.now());
        process.setProcessedFiles(0);
        process.setProgress(0);

        log.info("💾 Persisting new process with status: {}", ProcessStatus.PENDING);
        processRepository.save(process);
        log.info("✅ Process created and persisted with ID: {} | Status: {}", 
                process.getId(), process.getStatus());

        // 🔥 async REAL
        asyncExecutor.execute(process.getId(), request);
        log.debug("Async execution triggered for process: {}", process.getId());

        return new StartProcessResponse(
                process.getId(),
                ProcessStatus.PENDING,
                "Process started successfully"
        );
    }

    @Override
    public ProcessStatusResponse status(UUID processId) {
        log.debug("Fetching status for process: {}", processId);

        ProcessEntity process = processRepository.findById(processId)
                .orElseThrow(() -> {
                    log.warn("Process not found: {}", processId);
                    return new ProcessNotFoundException(processId);
                });

        // Obtener resultados parciales
        List<ProcessResultEntity> results = resultRepository.findByProcessId(processId);

        // Calcular estadísticas
        long totalWords = results.stream()
                .filter(ProcessResultEntity::isSuccess)
                .mapToLong(ProcessResultEntity::getTotalWords)
                .sum();

        long totalLines = results.stream()
                .filter(ProcessResultEntity::isSuccess)
                .mapToLong(ProcessResultEntity::getTotalLines)
                .sum();

        List<String> filesProcessed = results.stream()
                .filter(ProcessResultEntity::isSuccess)
                .map(ProcessResultEntity::getFileName)
                .collect(Collectors.toList());

        // Calcular palabras más frecuentes globales (tomando las top 5 de todos los archivos)
        List<String> mostFrequentWords = results.stream()
                .filter(ProcessResultEntity::isSuccess)
                .flatMap(r -> r.getMostFrequentWords().stream())
                .distinct()
                .limit(5)
                .collect(Collectors.toList());

        // Calcular tiempo estimado de finalización
        Instant estimatedCompletion = calculateEstimatedCompletion(process);

        // Crear objeto de progreso
        ProcessStatusResponse.ProgressInfo progressInfo = new ProcessStatusResponse.ProgressInfo(
                process.getTotalFiles(),
                process.getProcessedFiles(),
                process.getProgress()
        );

        // Crear resumen de resultados
        ProcessStatusResponse.ResultsSummary resultsSummary = new ProcessStatusResponse.ResultsSummary(
                totalWords,
                totalLines,
                mostFrequentWords,
                filesProcessed
        );

        return new ProcessStatusResponse(
                process.getId(),
                process.getStatus(),
                progressInfo,
                process.getStartedAt(),
                process.getFinishedAt(),
                estimatedCompletion,
                resultsSummary
        );
    }

    private Instant calculateEstimatedCompletion(ProcessEntity process) {
        if (process.getStatus() == ProcessStatus.COMPLETED || 
            process.getStatus() == ProcessStatus.FAILED || 
            process.getStatus() == ProcessStatus.STOPPED) {
            return process.getFinishedAt();
        }

        if (process.getProcessedFiles() == 0 || process.getTotalFiles() == 0) {
            return null;
        }

        long elapsedSeconds = Instant.now().getEpochSecond() - process.getStartedAt().getEpochSecond();
        long avgSecondsPerFile = elapsedSeconds / process.getProcessedFiles();
        long remainingFiles = process.getTotalFiles() - process.getProcessedFiles();
        long estimatedRemainingSeconds = avgSecondsPerFile * remainingFiles;

        return Instant.now().plusSeconds(estimatedRemainingSeconds);
    }

    @Override
    public StopProcessResponse stop(UUID processId) {
        // Verificar que el proceso existe
        ProcessEntity process = processRepository.findById(processId)
                .orElseThrow(() -> {
                    log.warn("❌ Cannot stop - process not found: {}", processId);
                    return new ProcessNotFoundException(processId);
                });
        
        // Usar el patrón State para manejar la transición
        ProcessState currentState = stateFactory.createState(process.getStatus());
        currentState.stop(process, asyncExecutor);
        
        // Retornar respuesta (el estado ya manejó la interrupción si era necesario)
        return new StopProcessResponse(
                processId,
                "Proceso detenido",
                false
        );
    }

    @Override
    public StopProcessResponse pause(UUID processId) {
        // Verificar que el proceso existe
        ProcessEntity process = processRepository.findById(processId)
                .orElseThrow(() -> {
                    log.warn("❌ Cannot pause - process not found: {}", processId);
                    return new ProcessNotFoundException(processId);
                });
        
        // Usar el patrón State para manejar la transición
        ProcessState currentState = stateFactory.createState(process.getStatus());
        currentState.pause(process);
        
        return new StopProcessResponse(
                processId,
                "Proceso pausado. Los workers terminarán el archivo actual y se detendrán",
                false
        );
    }

    @Override
    public StartProcessResponse resume(UUID processId) {
        // Verificar que el proceso existe
        ProcessEntity process = processRepository.findById(processId)
                .orElseThrow(() -> {
                    log.warn("❌ Cannot resume - process not found: {}", processId);
                    return new ProcessNotFoundException(processId);
                });
        
        // Crear la petición para reiniciar
        StartProcessRequest request = new StartProcessRequest(
            process.getFileType(),
            process.getInputFolder()
        );
        
        // Usar el patrón State para manejar la transición
        ProcessState currentState = stateFactory.createState(process.getStatus());
        currentState.resume(process, request, asyncExecutor);
        
        return new StartProcessResponse(
                processId,
                ProcessStatus.RUNNING,
                "Proceso reanudado exitosamente con workers reiniciados"
        );
    }

    @Override
    public List<ProcessListResponse> list() {
        return processRepository.findAll().stream()
                .map(p -> new ProcessListResponse(
                        p.getId(),
                        p.getStatus(),
                        p.getProgress(),
                        p.getProcessedFiles(),
                        p.getTotalFiles(),
                        p.getStartedAt(),
                        p.getFinishedAt()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public ProcessResultsResponse results(UUID processId) {
        ProcessEntity process = processRepository.findById(processId)
                .orElseThrow(() -> new ProcessNotFoundException(processId));

        List<ProcessResultEntity> results = resultRepository.findByProcessId(processId);

        // Mapear resultados individuales (sin summary)
        List<ProcessResultsResponse.FileResult> fileResults = results.stream()
                .map(r -> new ProcessResultsResponse.FileResult(
                        r.getFileName(),
                        r.isSuccess(),
                        r.getTotalLines(),
                        r.getTotalWords(),
                        r.getTotalCharacters(),
                        r.getMostFrequentWords(),
                        r.getErrorMessage()
                ))
                .collect(Collectors.toList());

        return new ProcessResultsResponse(fileResults);
    }
}

