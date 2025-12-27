package com.kinetic.filesprocessorkinetic.strategy;

import com.kinetic.filesprocessorkinetic.domain.ProcessResultEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.FileType;

import java.nio.file.Path;

/**
 * STRATEGY PATTERN - Interface
 * 
 * <p>This interface defines the Strategy pattern for file processing.
 * 
 * <h3>What is the Strategy Pattern?</h3>
 * The Strategy pattern defines a family of algorithms (file processors),
 * encapsulates each one, and makes them interchangeable. Strategy lets the
 * algorithm vary independently from clients that use it.
 * 
 * <h3>Why use Strategy Pattern here?</h3>
 * <ul>
 *   <li><b>Extensibility</b>: Easy to add new file types (PDF, CSV, XML, JSON) without modifying existing code</li>
 *   <li><b>Single Responsibility</b>: Each processor handles only one file type</li>
 *   <li><b>Open/Closed Principle</b>: Open for extension (new processors), closed for modification</li>
 *   <li><b>Runtime Selection</b>: The appropriate processor is selected at runtime based on file type</li>
 *   <li><b>Testability</b>: Each strategy can be tested independently</li>
 * </ul>
 * 
 * <h3>Design Decision</h3>
 * Instead of using a giant switch/if-else statement for different file types,
 * we delegate the processing logic to specialized implementations. This makes
 * the system more maintainable and scalable.
 * 
 * <h3>Usage Example</h3>
 * <pre>
 * FileProcessor processor = factory.getProcessor(FileType.TXT);
 * ProcessResultEntity result = processor.process(filePath);
 * </pre>
 * 
 * @see TxtFileProcessor
 * @see FileProcessorFactory
 */
public interface FileProcessor {
    
    /**
     * Checks if this processor supports the given file type.
     * 
     * @param type the file type to check
     * @return true if this processor can handle the file type, false otherwise
     */
    boolean supports(FileType type);
    
    /**
     * Processes a file and generates detailed analysis results.
     * 
     * <p>This is the core method of the Strategy pattern. Each implementation
     * defines its own algorithm for processing files.
     * 
     * @param file the path to the file to process
     * @return ProcessResultEntity containing analysis results or error information
     */
    ProcessResultEntity process(Path file);
}
