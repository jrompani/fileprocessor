package com.kinetic.filesprocessorkinetic.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * CUSTOM VALIDATION PATTERN - Example Custom Validator
 * 
 * <p>This demonstrates how to create custom validation annotations
 * when built-in validators are not sufficient.
 * 
 * <h3>Usage Example</h3>
 * <pre>
 * public record MyRequest(
 *     {@literal @}ValidPath
 *     String folderPath
 * ) {}
 * </pre>
 * 
 * <h3>How to Create Custom Validators</h3>
 * <ol>
 *   <li>Create annotation (this file)</li>
 *   <li>Create validator class implementing ConstraintValidator</li>
 *   <li>Link them with @Constraint annotation</li>
 * </ol>
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PathValidator.class)
@Documented
public @interface ValidPath {
    
    String message() default "Invalid file path";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Whether to check if path exists
     */
    boolean checkExists() default false;
    
    /**
     * Whether to check if path is a directory
     */
    boolean mustBeDirectory() default true;
}
