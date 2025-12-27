package com.kinetic.filesprocessorkinetic.domain.enums;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProcessStatusTest {

    @Test
    void testEnumValues() {
        // When
        ProcessStatus[] statuses = ProcessStatus.values();

        // Then
        assertThat(statuses).hasSize(6);
        assertThat(statuses).containsExactly(
                ProcessStatus.PENDING,
                ProcessStatus.RUNNING,
                ProcessStatus.PAUSED,
                ProcessStatus.COMPLETED,
                ProcessStatus.FAILED,
                ProcessStatus.STOPPED
        );
    }

    @Test
    void testValueOf() {
        // When & Then
        assertThat(ProcessStatus.valueOf("PENDING")).isEqualTo(ProcessStatus.PENDING);
        assertThat(ProcessStatus.valueOf("RUNNING")).isEqualTo(ProcessStatus.RUNNING);
        assertThat(ProcessStatus.valueOf("PAUSED")).isEqualTo(ProcessStatus.PAUSED);
        assertThat(ProcessStatus.valueOf("STOPPED")).isEqualTo(ProcessStatus.STOPPED);
        assertThat(ProcessStatus.valueOf("COMPLETED")).isEqualTo(ProcessStatus.COMPLETED);
        assertThat(ProcessStatus.valueOf("FAILED")).isEqualTo(ProcessStatus.FAILED);
    }

    @Test
    void testEnumEquality() {
        // Given
        ProcessStatus status1 = ProcessStatus.RUNNING;
        ProcessStatus status2 = ProcessStatus.RUNNING;
        ProcessStatus status3 = ProcessStatus.COMPLETED;

        // Then
        assertThat(status1).isEqualTo(status2);
        assertThat(status1).isNotEqualTo(status3);
    }

    @Test
    void testEnumToString() {
        // Then
        assertThat(ProcessStatus.PENDING.toString()).isEqualTo("PENDING");
        assertThat(ProcessStatus.RUNNING.toString()).isEqualTo("RUNNING");
        assertThat(ProcessStatus.PAUSED.toString()).isEqualTo("PAUSED");
        assertThat(ProcessStatus.STOPPED.toString()).isEqualTo("STOPPED");
        assertThat(ProcessStatus.COMPLETED.toString()).isEqualTo("COMPLETED");
        assertThat(ProcessStatus.FAILED.toString()).isEqualTo("FAILED");
    }
}
