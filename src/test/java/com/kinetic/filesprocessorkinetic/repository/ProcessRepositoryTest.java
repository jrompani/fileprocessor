package com.kinetic.filesprocessorkinetic.repository;

import com.kinetic.filesprocessorkinetic.domain.ProcessEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProcessRepositoryTest {

    @Autowired
    private ProcessRepository processRepository;

    @Test
    void save_ShouldPersistProcess() {
        // Given
        ProcessEntity process = new ProcessEntity();
        process.setStatus(ProcessStatus.PENDING);
        process.setStartedAt(Instant.now());
        process.setTotalFiles(10);
        process.setProcessedFiles(0);
        process.setProgress(0);

        // When
        ProcessEntity saved = processRepository.save(process);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(ProcessStatus.PENDING);
    }

    @Test
    void findStatusById_ShouldReturnOnlyStatus() {
        // Given
        ProcessEntity process = new ProcessEntity();
        process.setStatus(ProcessStatus.RUNNING);
        process.setStartedAt(Instant.now());
        ProcessEntity saved = processRepository.save(process);

        // When
        ProcessStatus status = processRepository.findStatusById(saved.getId());

        // Then
        assertThat(status).isEqualTo(ProcessStatus.RUNNING);
    }

    @Test
    void updateStatus_ShouldUpdateOnlyStatus() {
        // Given
        ProcessEntity process = new ProcessEntity();
        process.setStatus(ProcessStatus.PENDING);
        process.setStartedAt(Instant.now());
        process.setProcessedFiles(5);
        ProcessEntity saved = processRepository.save(process);

        // When
        processRepository.updateStatus(saved.getId(), ProcessStatus.RUNNING);
        processRepository.flush();

        // Then
        ProcessEntity updated = processRepository.findById(saved.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(ProcessStatus.RUNNING);
        assertThat(updated.getProcessedFiles()).isEqualTo(5); // Should remain unchanged
    }

    @Test
    void updateProgress_ShouldUpdateProgressFields() {
        // Given
        ProcessEntity process = new ProcessEntity();
        process.setStatus(ProcessStatus.RUNNING);
        process.setStartedAt(Instant.now());
        process.setTotalFiles(100);
        ProcessEntity saved = processRepository.save(process);

        // When
        processRepository.updateProgress(saved.getId(), 50, 50);
        processRepository.flush();

        // Then
        ProcessEntity updated = processRepository.findById(saved.getId()).orElseThrow();
        assertThat(updated.getProcessedFiles()).isEqualTo(50);
        assertThat(updated.getProgress()).isEqualTo(50);
    }

    @Test
    void updateTotalFiles_ShouldUpdateTotalFilesOnly() {
        // Given
        ProcessEntity process = new ProcessEntity();
        process.setStatus(ProcessStatus.RUNNING);
        process.setStartedAt(Instant.now());
        ProcessEntity saved = processRepository.save(process);

        // When
        processRepository.updateTotalFiles(saved.getId(), 100);
        processRepository.flush();

        // Then
        ProcessEntity updated = processRepository.findById(saved.getId()).orElseThrow();
        assertThat(updated.getTotalFiles()).isEqualTo(100);
    }

    @Test
    void updateStatusAndFinishedAt_ShouldUpdateBothFields() {
        // Given
        ProcessEntity process = new ProcessEntity();
        process.setStatus(ProcessStatus.RUNNING);
        process.setStartedAt(Instant.now());
        ProcessEntity saved = processRepository.save(process);

        // When
        Instant finishTime = Instant.now();
        processRepository.updateStatusAndFinishedAt(
                saved.getId(),
                ProcessStatus.COMPLETED,
                finishTime
        );
        processRepository.flush();

        // Then
        ProcessEntity updated = processRepository.findById(saved.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(ProcessStatus.COMPLETED);
        assertThat(updated.getFinishedAt()).isNotNull();
    }

    @Test
    void findAll_ShouldReturnAllProcesses() {
        // Given
        ProcessEntity process1 = new ProcessEntity();
        process1.setStatus(ProcessStatus.COMPLETED);
        process1.setStartedAt(Instant.now());

        ProcessEntity process2 = new ProcessEntity();
        process2.setStatus(ProcessStatus.RUNNING);
        process2.setStartedAt(Instant.now());

        processRepository.save(process1);
        processRepository.save(process2);

        // When
        List<ProcessEntity> all = processRepository.findAll();

        // Then
        assertThat(all).hasSizeGreaterThanOrEqualTo(2);
    }
}
