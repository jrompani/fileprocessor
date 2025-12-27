package com.kinetic.filesprocessorkinetic.dto;

import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class StartProcessResponseTest {

    @Test
    void testRecordConstructor() {
        // Given
        UUID processId = UUID.randomUUID();

        // When
        StartProcessResponse response = new StartProcessResponse(processId, ProcessStatus.PENDING, "Process started successfully");

        // Then
        assertThat(response.processId()).isEqualTo(processId);
        assertThat(response.status()).isEqualTo(ProcessStatus.PENDING);
        assertThat(response.message()).isEqualTo("Process started successfully");
    }

    @Test
    void testEqualsAndHashCode() {
        // Given
        UUID processId = UUID.randomUUID();
        StartProcessResponse response1 = new StartProcessResponse(processId, ProcessStatus.PENDING, "Message");
        StartProcessResponse response2 = new StartProcessResponse(processId, ProcessStatus.PENDING, "Message");
        StartProcessResponse response3 = new StartProcessResponse(UUID.randomUUID(), ProcessStatus.RUNNING, "Different");

        // Then
        assertThat(response1).isEqualTo(response2);
        assertThat(response1).isNotEqualTo(response3);
        assertThat(response1.hashCode()).isEqualTo(response2.hashCode());
    }

    @Test
    void testToString() {
        // Given
        UUID processId = UUID.randomUUID();
        StartProcessResponse response = new StartProcessResponse(processId, ProcessStatus.PENDING, "Test message");

        // When
        String toString = response.toString();

        // Then
        assertThat(toString).contains("processId");
        assertThat(toString).contains("status");
        assertThat(toString).contains("message");
        assertThat(toString).contains("Test message");
    }
}
