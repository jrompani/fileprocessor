package com.kinetic.filesprocessorkinetic.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * CUSTOM VALIDATION PATTERN - Validator Implementation
 * 
 * <p>This class implements the actual validation logic for @ValidPath annotation.
 * 
 * <h3>Validation Rules</h3>
 * <ul>
 *   <li>Path must be syntactically valid</li>
 *   <li>Optionally checks if path exists (configurable)</li>
 *   <li>Optionally checks if path is a directory (configurable)</li>
 * </ul>
 * 
 * <h3>Design Pattern Benefit</h3>
 * This validator can be reused anywhere in the application just by
 * adding the @ValidPath annotation. No code duplication!
 */
public class PathValidator implements ConstraintValidator<ValidPath, String> {
    
    private boolean checkExists;
    private boolean mustBeDirectory;
    
    @Override
    public void initialize(ValidPath annotation) {
        this.checkExists = annotation.checkExists();
        this.mustBeDirectory = annotation.mustBeDirectory();
    }
    
    @Override
    public boolean isValid(String pathString, ConstraintValidatorContext context) {
        if (pathString == null || pathString.isBlank()) {
            return false;
        }
        
        try {
            Path path = Paths.get(pathString);
            
            // Check if path exists (if configured)
            if (checkExists && !Files.exists(path)) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                    "Path does not exist: " + pathString
                ).addConstraintViolation();
                return false;
            }
            
            // Check if path is a directory (if configured)
            if (checkExists && mustBeDirectory && !Files.isDirectory(path)) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                    "Path is not a directory: " + pathString
                ).addConstraintViolation();
                return false;
            }
            
            return true;
            
        } catch (InvalidPathException e) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                "Invalid path syntax: " + e.getMessage()
            ).addConstraintViolation();
            return false;
        }
    }
}
