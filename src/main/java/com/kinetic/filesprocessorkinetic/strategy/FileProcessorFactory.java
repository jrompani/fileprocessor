package com.kinetic.filesprocessorkinetic.strategy;

import com.kinetic.filesprocessorkinetic.domain.enums.FileType;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * FACTORY PATTERN - Factory for FileProcessor instances
 * 
 * <p>This class implements the Factory Method pattern to create appropriate
 * file processor instances based on the requested file type.
 * 
 * <h3>What is the Factory Pattern?</h3>
 * The Factory pattern provides an interface for creating objects, but lets
 * subclasses or implementations decide which class to instantiate. It promotes
 * loose coupling by eliminating the need to bind application-specific classes
 * into the code.
 * 
 * <h3>Why use Factory Pattern here?</h3>
 * <ul>
 *   <li><b>Centralized Creation</b>: All processor creation logic is in one place</li>
 *   <li><b>Loose Coupling</b>: Clients don't need to know concrete processor classes</li>
 *   <li><b>Dependency Injection</b>: Spring manages all processor instances</li>
 *   <li><b>Easy Extension</b>: Adding new processors requires minimal changes</li>
 *   <li><b>Runtime Selection</b>: Processor selection happens at runtime based on file type</li>
 * </ul>
 * 
 * <h3>Design Decision</h3>
 * Instead of having ProcessAsyncExecutor create processors directly with 'new',
 * we delegate this responsibility to the factory. This allows:
 * <ol>
 *   <li>Spring to manage processor lifecycle and dependencies</li>
 *   <li>Easy addition of new file types without changing existing code</li>
 *   <li>Potential for caching, pooling, or other creation strategies</li>
 * </ol>
 * 
 * <h3>How it works</h3>
 * <ol>
 *   <li>Spring injects all available FileProcessor implementations via constructor</li>
 *   <li>Client requests a processor for a specific FileType</li>
 *   <li>Factory iterates through processors and returns the matching one</li>
 *   <li>If no match found, throws IllegalArgumentException</li>
 * </ol>
 * 
 * <h3>Usage Example</h3>
 * <pre>
 * FileProcessor processor = factory.getProcessor(FileType.TXT);
 * // Returns TxtFileProcessor instance managed by Spring
 * </pre>
 * 
 * <h3>Adding New Processors</h3>
 * To add support for a new file type:
 * <pre>
 * 1. Create new processor:
 *    {@code @Component}
 *    public class PdfFileProcessor implements FileProcessor { ... }
 * 
 * 2. Spring will automatically inject it into this factory
 * 3. No changes needed to this class!
 * </pre>
 * 
 * @see FileProcessor
 * @see TxtFileProcessor
 */
@Component
public class FileProcessorFactory {

    private final List<FileProcessor> processors;

    /**
     * Constructor with Dependency Injection.
     * 
     * <p>Spring automatically discovers all beans implementing FileProcessor
     * and injects them as a list. This is the key to making the factory
     * extensible without modification.
     * 
     * @param processors list of all available FileProcessor implementations
     */
    public FileProcessorFactory(List<FileProcessor> processors) {
        this.processors = processors;
    }

    /**
     * Factory Method - Returns the appropriate processor for the given file type.
     * 
     * <p>This method implements the core factory logic:
     * <ol>
     *   <li>Iterates through all available processors</li>
     *   <li>Asks each if it supports the requested type</li>
     *   <li>Returns the first matching processor</li>
     *   <li>Throws exception if no processor found</li>
     * </ol>
     * 
     * <h3>Why not use switch/if-else?</h3>
     * Using iteration + supports() method makes this extensible.
     * Adding new processors doesn't require modifying this method.
     * 
     * @param fileType the type of file to process
     * @return the appropriate FileProcessor implementation
     * @throws IllegalArgumentException if no processor supports the file type
     */
    public FileProcessor getProcessor(FileType type) {
        return processors.stream()
                .filter(p -> p.supports(type))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unsupported file type: " + type
                        )
                );
    }
}
