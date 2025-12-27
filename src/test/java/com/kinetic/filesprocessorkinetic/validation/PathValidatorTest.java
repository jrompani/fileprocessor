package com.kinetic.filesprocessorkinetic.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class PathValidatorTest {

    private Validator validator;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void validate_ShouldPass_WhenPathExists() throws Exception {
        // Given
        Path existingDir = tempDir.resolve("existing");
        Files.createDirectory(existingDir);

        TestDto dto = new TestDto(existingDir.toString());

        // When
        Set<ConstraintViolation<TestDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    void validate_ShouldFail_WhenPathIsNull() {
        // Given
        TestDto dto = new TestDto(null);

        // When
        Set<ConstraintViolation<TestDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    void validate_ShouldFail_WhenPathIsEmpty() {
        // Given
        TestDto dto = new TestDto("");

        // When
        Set<ConstraintViolation<TestDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    void validate_ShouldFail_WhenPathIsBlank() {
        // Given
        TestDto dto = new TestDto("   ");

        // When
        Set<ConstraintViolation<TestDto>> violations = validator.validate(dto);

        // Then
        assertThat(violations).isNotEmpty();
    }

    // Helper class for testing
    static class TestDto {
        @ValidPath
        private String path;

        public TestDto(String path) {
            this.path = path;
        }

        public String getPath() {
            return path;
        }
    }
}
