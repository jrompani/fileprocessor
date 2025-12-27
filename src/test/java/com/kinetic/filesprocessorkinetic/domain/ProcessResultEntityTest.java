package com.kinetic.filesprocessorkinetic.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProcessResultEntityTest {

    @Test
    void testSuccessFactory() {
        // When
        ProcessResultEntity result = ProcessResultEntity.success(
                "test.txt",
                100L,
                500L,
                2500L,
                List.of("word1", "word2", "word3")
        );

        // Then
        assertThat(result.getFileName()).isEqualTo("test.txt");
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getTotalLines()).isEqualTo(100L);
        assertThat(result.getTotalWords()).isEqualTo(500L);
        assertThat(result.getTotalCharacters()).isEqualTo(2500L);
        assertThat(result.getMostFrequentWords()).containsExactly("word1", "word2", "word3");
        assertThat(result.getErrorMessage()).isNull();
    }

    @Test
    void testFailureFactory() {
        // When
        ProcessResultEntity result = ProcessResultEntity.failure(
                "error.txt",
                "File not found"
        );

        // Then
        assertThat(result.getFileName()).isEqualTo("error.txt");
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getTotalLines()).isZero();
        assertThat(result.getTotalWords()).isZero();
        assertThat(result.getTotalCharacters()).isZero();
        assertThat(result.getMostFrequentWords()).isEmpty();
        assertThat(result.getErrorMessage()).isEqualTo("File not found");
    }

    @Test
    void testEmptyMostFrequentWords() {
        // When
        ProcessResultEntity result = ProcessResultEntity.success("empty.txt", 0L, 0L, 0L, List.of());

        // Then
        assertThat(result.getMostFrequentWords()).isEmpty();
    }
}
