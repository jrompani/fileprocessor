package com.kinetic.filesprocessorkinetic.dto;

import com.kinetic.filesprocessorkinetic.domain.enums.FileType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StartProcessRequestTest {

    @Test
    void testRecordConstructor() {
        // When
        StartProcessRequest request = new StartProcessRequest(FileType.TXT, "c:/test/path");

        // Then
        assertThat(request.fileType()).isEqualTo(FileType.TXT);
        assertThat(request.inputFolder()).isEqualTo("c:/test/path");
    }

    @Test
    void testEqualsAndHashCode() {
        // Given
        StartProcessRequest request1 = new StartProcessRequest(FileType.TXT, "c:/test/path");
        StartProcessRequest request2 = new StartProcessRequest(FileType.TXT, "c:/test/path");
        StartProcessRequest request3 = new StartProcessRequest(FileType.TXT, "/different/path");

        // Then
        assertThat(request1).isEqualTo(request2);
        assertThat(request1).isNotEqualTo(request3);
        assertThat(request1.hashCode()).isEqualTo(request2.hashCode());
    }

    @Test
    void testToString() {
        // Given
        StartProcessRequest request = new StartProcessRequest(FileType.TXT, "c:/test/path");

        // When
        String toString = request.toString();

        // Then
        assertThat(toString).contains("fileType");
        assertThat(toString).contains("inputFolder");
        assertThat(toString).contains("c:/test/path");
    }
}
