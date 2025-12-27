package com.kinetic.filesprocessorkinetic;

import com.kinetic.filesprocessorkinetic.domain.ProcessEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import com.kinetic.filesprocessorkinetic.repository.ProcessRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class ConcurrencyTest {

    @Autowired
    private ProcessRepository processRepository;

    @Test
    void atomicUpdates_ShouldHandleConcurrentWrites() throws InterruptedException, ExecutionException {
        // Given
        ProcessEntity process = new ProcessEntity();
        process.setStatus(ProcessStatus.RUNNING);
        process.setStartedAt(Instant.now());
        process.setTotalFiles(100);
        process.setProcessedFiles(0);
        process.setProgress(0);

        ProcessEntity saved = processRepository.save(process);
        UUID processId = saved.getId();

        // When - Simulate 10 workers updating progress concurrently
        int numThreads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < numThreads; i++) {
            final int workerId = i;
            Future<?> future = executor.submit(() -> {
                for (int j = 0; j < 10; j++) {
                    int processed = workerId * 10 + j + 1;
                    int progress = (processed * 100) / 100;
                    processRepository.updateProgress(processId, processed, progress);
                }
            });
            futures.add(future);
        }

        // Wait for all threads to complete
        for (Future<?> future : futures) {
            future.get();
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        // Then - Verify final state
        ProcessEntity updated = processRepository.findById(processId).orElseThrow();
        assertThat(updated.getProcessedFiles()).isGreaterThan(0);
        assertThat(updated.getProgress()).isGreaterThan(0);
    }

    @Test
    void optimisticLocking_ShouldPreventLostUpdates() {
        // Given
        ProcessEntity process = new ProcessEntity();
        process.setStatus(ProcessStatus.PENDING);
        process.setStartedAt(Instant.now());

        ProcessEntity saved = processRepository.saveAndFlush(process);

        // When - Simulate two concurrent reads and updates
        ProcessEntity process1 = processRepository.findById(saved.getId()).orElseThrow();
        ProcessEntity process2 = processRepository.findById(saved.getId()).orElseThrow();

        process1.setStatus(ProcessStatus.RUNNING);
        processRepository.saveAndFlush(process1); // Should succeed and increment version

        process2.setStatus(ProcessStatus.FAILED);
        
        // Then - Second save should detect version conflict
        assertThatThrownBy(() -> processRepository.saveAndFlush(process2))
                .isInstanceOf(Exception.class);
    }

    @Test
    void multipleProcesses_ShouldRunIndependently() throws InterruptedException {
        // Given
        int numProcesses = 5;
        List<ProcessEntity> processes = new ArrayList<>();

        for (int i = 0; i < numProcesses; i++) {
            ProcessEntity process = new ProcessEntity();
            process.setStatus(ProcessStatus.PENDING);
            process.setStartedAt(Instant.now());
            processes.add(processRepository.save(process));
        }

        // When - Update all processes concurrently
        ExecutorService executor = Executors.newFixedThreadPool(numProcesses);
        CountDownLatch latch = new CountDownLatch(numProcesses);

        for (ProcessEntity process : processes) {
            executor.submit(() -> {
                try {
                    processRepository.updateStatus(process.getId(), ProcessStatus.RUNNING);
                    Thread.sleep(100);
                    processRepository.updateProgress(process.getId(), 50, 50);
                    Thread.sleep(100);
                    processRepository.updateStatusAndFinishedAt(
                            process.getId(),
                            ProcessStatus.COMPLETED,
                            Instant.now()
                    );
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        // Then - All processes should be completed
        for (ProcessEntity process : processes) {
            ProcessEntity updated = processRepository.findById(process.getId()).orElseThrow();
            assertThat(updated.getStatus()).isEqualTo(ProcessStatus.COMPLETED);
            assertThat(updated.getProcessedFiles()).isEqualTo(50);
            assertThat(updated.getProgress()).isEqualTo(50);
        }
    }
}
