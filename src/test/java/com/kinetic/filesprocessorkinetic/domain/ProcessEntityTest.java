package com.kinetic.filesprocessorkinetic.domain;

import com.kinetic.filesprocessorkinetic.domain.enums.FileType;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProcessEntityTest {

    @Test
    void testDefaultConstructor() {
        // When
        ProcessEntity entity = new ProcessEntity();

        // Then
        assertThat(entity.getId()).isNull();
        assertThat(entity.getInputFolder()).isNull();
        assertThat(entity.getStatus()).isNull();
        assertThat(entity.getTotalFiles()).isZero();
        assertThat(entity.getProcessedFiles()).isZero();
        assertThat(entity.getStartedAt()).isNull();
        assertThat(entity.getFinishedAt()).isNull();
    }

    @Test
    void testSettersAndGetters() {
        // Given
        ProcessEntity entity = new ProcessEntity();
        Instant now = Instant.now();
        UUID id = UUID.randomUUID();

        // When
        entity.setId(id);
        entity.setInputFolder("/test/path");
        entity.setStatus(ProcessStatus.RUNNING);
        entity.setFileType(FileType.TXT);
        entity.setTotalFiles(10);
        entity.setProcessedFiles(5);
        entity.setProgress(50);
        entity.setStartedAt(now);
        entity.setFinishedAt(now.plusSeconds(60));

        // Then
        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getInputFolder()).isEqualTo("/test/path");
        assertThat(entity.getStatus()).isEqualTo(ProcessStatus.RUNNING);
        assertThat(entity.getFileType()).isEqualTo(FileType.TXT);
        assertThat(entity.getTotalFiles()).isEqualTo(10);
        assertThat(entity.getProcessedFiles()).isEqualTo(5);
        assertThat(entity.getProgress()).isEqualTo(50);
        assertThat(entity.getStartedAt()).isEqualTo(now);
        assertThat(entity.getFinishedAt()).isEqualTo(now.plusSeconds(60));
    }

    @Test
    void testIncrementProcessedFiles() {
        // Given
        ProcessEntity entity = new ProcessEntity();
        entity.setProcessedFiles(5);

        // When
        entity.setProcessedFiles(entity.getProcessedFiles() + 1);

        // Then
        assertThat(entity.getProcessedFiles()).isEqualTo(6);
    }
}
