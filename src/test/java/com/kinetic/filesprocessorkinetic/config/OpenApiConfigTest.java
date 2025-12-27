package com.kinetic.filesprocessorkinetic.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigTest {

    @Test
    void testApiBean() {
        // Given
        OpenApiConfig config = new OpenApiConfig();

        // When
        OpenAPI openAPI = config.api();

        // Then
        assertThat(openAPI).isNotNull();
        assertThat(openAPI.getInfo()).isNotNull();
        assertThat(openAPI.getInfo().getTitle()).isEqualTo("Files Processor Kinetic API");
        assertThat(openAPI.getInfo().getVersion()).isEqualTo("1.0.0");
        assertThat(openAPI.getInfo().getDescription()).contains("Asynchronous multi-threaded file processing system");
    }

    @Test
    void testOpenAPIConfiguration() {
        // Given
        OpenApiConfig config = new OpenApiConfig();

        // When
        OpenAPI openAPI = config.api();

        // Then
        assertThat(openAPI.getInfo().getContact()).isNotNull();
        assertThat(openAPI.getInfo().getContact().getName()).isEqualTo("Kinetic Team");
        assertThat(openAPI.getInfo().getLicense()).isNotNull();
        assertThat(openAPI.getInfo().getLicense().getName()).isEqualTo("Apache 2.0");
        assertThat(openAPI.getServers()).hasSize(2);
    }
}
