package com.kinetic.filesprocessorkinetic.dto;

import com.kinetic.filesprocessorkinetic.domain.enums.FileType;
import com.kinetic.filesprocessorkinetic.validation.ValidPath;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * VALIDATION PATTERN - Request DTO with Bean Validation
 * 
 * <p>This DTO demonstrates declarative validation using Jakarta Bean Validation.
 * Validations are applied automatically before the controller method executes.
 * 
 * <h3>Design Pattern: Validation Pattern</h3>
 * Instead of manual if-else checks in controllers/services, we use annotations
 * to declare constraints. Spring automatically validates and returns proper
 * error responses.
 * 
 * <h3>Benefits</h3>
 * <ul>
 *   <li><b>Declarative</b>: Validation rules visible in the DTO itself</li>
 *   <li><b>Automatic</b>: No boilerplate validation code needed</li>
 *   <li><b>Consistent</b>: Same validation logic everywhere</li>
 *   <li><b>Self-Documenting</b>: Swagger shows validation rules automatically</li>
 *   <li><b>Fail-Fast</b>: Invalid requests rejected before business logic</li>
 * </ul>
 * 
 * <h3>How It Works</h3>
 * <ol>
 *   <li>Client sends request with invalid data</li>
 *   <li>Spring validates DTO before calling controller</li>
 *   <li>If invalid, MethodArgumentNotValidException is thrown</li>
 *   <li>GlobalExceptionHandler converts it to ErrorResponse</li>
 *   <li>Client receives 400 Bad Request with error details</li>
 * </ol>
 * 
 * @param fileType Type of files to process (must not be null)
 * @param inputFolder Path to folder containing files (must be valid path)
 */
public record StartProcessRequest(
        
        @NotNull(message = "File type is required")
        FileType fileType,
        
        @NotBlank(message = "Input folder path is required")
        @Size(min = 1, max = 500, message = "Input folder path must be between 1 and 500 characters")
        @Pattern(regexp = "^[^<>:|?*]*$", message = "Input folder path contains invalid characters")
        @ValidPath(checkExists = true, mustBeDirectory = true, message = "Input folder must be an existing directory")
        String inputFolder
) {}
