package com.kinetic.filesprocessorkinetic.config;

import org.junit.jupiter.api.Test;

import java.util.concurrent.Executor;

import static org.assertj.core.api.Assertions.assertThat;

class AsyncConfigTest {

    @Test
    void testTaskExecutorBean() {
        // Given
        AsyncConfig asyncConfig = new AsyncConfig();

        // When
        Executor executor = asyncConfig.taskExecutor();

        // Then
        assertThat(executor).isNotNull();
    }
}
