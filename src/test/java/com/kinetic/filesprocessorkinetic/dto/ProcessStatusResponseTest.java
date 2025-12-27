package com.kinetic.filesprocessorkinetic.dto;

import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProcessStatusResponseTest {

    @Test
    void testFullConstructor() {
        // Given
        UUID processId = UUID.randomUUID();
        ProcessStatusResponse.ProgressInfo progress = new ProcessStatusResponse.ProgressInfo(100, 75, 75);
        ProcessStatusResponse.ResultsSummary results = new ProcessStatusResponse.ResultsSummary(
                5000L,
                250L,
                List.of("word1", "word2", "word3"),
                List.of("file1.txt", "file2.txt", "file3.txt")
        );
        Instant started = Instant.now();
        Instant finished = started.plusSeconds(3600);
        Instant estimated = started.plusSeconds(1800);

        // When
        ProcessStatusResponse response = new ProcessStatusResponse(
                processId,
                ProcessStatus.RUNNING,
                progress,
                started,
                finished,
                estimated,
                results
        );

        // Then
        assertThat(response.getProcessId()).isEqualTo(processId);
        assertThat(response.getStatus()).isEqualTo(ProcessStatus.RUNNING);
        assertThat(response.getProgress()).isEqualTo(progress);
        assertThat(response.getStartedAt()).isEqualTo(started);
        assertThat(response.getFinishedAt()).isEqualTo(finished);
        assertThat(response.getEstimatedCompletion()).isEqualTo(estimated);
        assertThat(response.getResults()).isEqualTo(results);
    }

    @Test
    void testProgressInfo() {
        // When
        ProcessStatusResponse.ProgressInfo progress = new ProcessStatusResponse.ProgressInfo(100, 75, 75);

        // Then
        assertThat(progress.getTotalFiles()).isEqualTo(100);
        assertThat(progress.getProcessedFiles()).isEqualTo(75);
        assertThat(progress.getPercentage()).isEqualTo(75);
    }

    @Test
    void testResultsSummary() {
        // When
        ProcessStatusResponse.ResultsSummary results = new ProcessStatusResponse.ResultsSummary(
                5000L,
                250L,
                List.of("word1", "word2", "word3"),
                List.of("file1.txt", "file2.txt", "file3.txt")
        );

        // Then
        assertThat(results.getTotalWords()).isEqualTo(5000L);
        assertThat(results.getTotalLines()).isEqualTo(250L);
        assertThat(results.getMostFrequentWords()).hasSize(3);
        assertThat(results.getFilesProcessed()).hasSize(3);
    }
}
