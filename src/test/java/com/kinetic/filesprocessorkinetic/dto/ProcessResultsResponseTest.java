package com.kinetic.filesprocessorkinetic.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProcessResultsResponseTest {

    @Test
    void testFileResultRecord() {
        // When
        ProcessResultsResponse.FileResult result = new ProcessResultsResponse.FileResult(
                "test.txt",
                true,
                100L,
                500L,
                2500L,
                List.of("word1", "word2", "word3"),
                null
        );

        // Then
        assertThat(result.fileName()).isEqualTo("test.txt");
        assertThat(result.success()).isTrue();
        assertThat(result.totalLines()).isEqualTo(100L);
        assertThat(result.totalWords()).isEqualTo(500L);
        assertThat(result.totalCharacters()).isEqualTo(2500L);
        assertThat(result.mostFrequentWords()).containsExactly("word1", "word2", "word3");
        assertThat(result.errorMessage()).isNull();
    }

    @Test
    void testFileResultWithError() {
        // When
        ProcessResultsResponse.FileResult result = new ProcessResultsResponse.FileResult(
                "error.txt",
                false,
                0L,
                0L,
                0L,
                List.of(),
                "File not found"
        );

        // Then
        assertThat(result.fileName()).isEqualTo("error.txt");
        assertThat(result.success()).isFalse();
        assertThat(result.totalLines()).isZero();
        assertThat(result.totalWords()).isZero();
        assertThat(result.totalCharacters()).isZero();
        assertThat(result.mostFrequentWords()).isEmpty();
        assertThat(result.errorMessage()).isEqualTo("File not found");
    }

    @Test
    void testProcessResultsResponse() {
        // Given
        List<ProcessResultsResponse.FileResult> results = List.of(
                new ProcessResultsResponse.FileResult("file1.txt", true, 10L, 50L, 250L, List.of("hello"), null),
                new ProcessResultsResponse.FileResult("file2.txt", true, 20L, 100L, 500L, List.of("world"), null)
        );

        // When
        ProcessResultsResponse response = new ProcessResultsResponse(results);

        // Then
        assertThat(response.files()).hasSize(2);
        assertThat(response.files()).containsExactlyElementsOf(results);
    }

    @Test
    void testEqualsAndHashCode() {
        // Given
        ProcessResultsResponse.FileResult result1 = new ProcessResultsResponse.FileResult(
                "test.txt", true, 10L, 50L, 250L, List.of("word"), null
        );
        ProcessResultsResponse.FileResult result2 = new ProcessResultsResponse.FileResult(
                "test.txt", true, 10L, 50L, 250L, List.of("word"), null
        );

        // Then
        assertThat(result1).isEqualTo(result2);
        assertThat(result1.hashCode()).isEqualTo(result2.hashCode());
    }

    @Test
    void testToString() {
        // Given
        ProcessResultsResponse.FileResult result = new ProcessResultsResponse.FileResult(
                "test.txt", true, 10L, 50L, 250L, List.of("word"), null
        );

        // When
        String toString = result.toString();

        // Then
        assertThat(toString).contains("test.txt");
        assertThat(toString).contains("true");
        assertThat(toString).contains("10");
        assertThat(toString).contains("50");
        assertThat(toString).contains("250");
    }
}
