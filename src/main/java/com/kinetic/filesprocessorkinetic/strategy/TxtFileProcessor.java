package com.kinetic.filesprocessorkinetic.strategy;

import com.kinetic.filesprocessorkinetic.domain.ProcessResultEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.FileType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/**
 * STRATEGY PATTERN - Concrete Implementation for TXT files
 * 
 * <p>This class is a concrete strategy that implements the FileProcessor interface.
 * It provides the specific algorithm for processing text files.
 * 
 * <h3>Responsibilities</h3>
 * <ul>
 *   <li>Read and analyze text files</li>
 *   <li>Calculate statistics (lines, words, characters)</li>
 *   <li>Identify most frequent words (excluding Spanish stopwords)</li>
 *   <li>Generate content summaries</li>
 * </ul>
 * 
 * <h3>Why this design?</h3>
 * By implementing FileProcessor, this class can be used interchangeably with
 * other file processors (e.g., PdfFileProcessor, CsvFileProcessor) without
 * changing the client code. The ProcessAsyncExecutor doesn't need to know
 * which specific processor it's using.
 * 
 * <h3>Future Extensions</h3>
 * New file types can be added by creating new implementations:
 * <pre>
 * public class PdfFileProcessor implements FileProcessor { ... }
 * public class CsvFileProcessor implements FileProcessor { ... }
 * public class JsonFileProcessor implements FileProcessor { ... }
 * </pre>
 * 
 * @see FileProcessor
 * @see FileProcessorFactory
 */
@Component
public class TxtFileProcessor implements FileProcessor {

    private static final Logger log = LoggerFactory.getLogger(TxtFileProcessor.class);
    private static final int MAX_FREQUENT_WORDS = 10;
    private static final int SUMMARY_MAX_CHARS = 500;

    @Override
    public boolean supports(FileType type) {
        return type == FileType.TXT;
    }

    @Override
    public ProcessResultEntity process(Path file) {
        log.debug("Processing file: {}", file.getFileName());
        try {
            // Leer el archivo una sola vez de manera eficiente
            String content = Files.readString(file);
            log.trace("File content read: {} characters", content.length());
            
            long totalCharacters = content.length();
            
            // Contar líneas sin leer el archivo nuevamente
            long totalLines = content.lines().count();
            
            // Extraer palabras y contar
            String cleanContent = content.toLowerCase()
                    .replaceAll("[^a-záéíóúñü\\s]", " ")
                    .trim();
            
            long totalWords = 0;
            String[] words = new String[0];
            
            if (!cleanContent.isEmpty()) {
                words = cleanContent.split("\\s+");
                totalWords = words.length;
            }
            
            // Calcular palabras más frecuentes
            List<String> mostFrequentWords = calculateMostFrequentWords(words);

            return ProcessResultEntity.success(
                    file.getFileName().toString(),
                    totalLines,
                    totalWords,
                    totalCharacters,
                    mostFrequentWords
            );

        } catch (Exception e) {
            log.error("Error processing file: {}", file.getFileName(), e);
            return ProcessResultEntity.failure(
                    file.getFileName().toString(),
                    e.getMessage()
            );
        }
    }

    /**
     * Calcula las palabras más frecuentes excluyendo palabras comunes
     */
    private List<String> calculateMostFrequentWords(String[] words) {
        // Palabras comunes a excluir
        Set<String> stopWords = Set.of(
                "el", "la", "de", "que", "y", "a", "en", "un", "ser", "se", 
                "no", "haber", "por", "con", "su", "para", "como", "estar", 
                "tener", "le", "lo", "todo", "pero", "más", "hacer", "o", 
                "poder", "decir", "este", "ir", "otro", "ese", "si", "me",
                "ya", "ver", "porque", "dar", "cuando", "él", "muy", "sin",
                "vez", "mucho", "saber", "qué", "sobre", "mi", "alguno", "mismo",
                "yo", "también", "hasta", "año", "dos", "querer", "entre", "así"
        );

        Map<String, Long> wordFrequency = Arrays.stream(words)
                .filter(word -> word.length() > 2) // Ignorar palabras muy cortas
                .filter(word -> !stopWords.contains(word))
                .collect(Collectors.groupingBy(
                        word -> word,
                        Collectors.counting()
                ));

        return wordFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(MAX_FREQUENT_WORDS)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * Genera un resumen tomando las primeras líneas del contenido
     */
    private String generateSummary(String content) {
        if (content.length() <= SUMMARY_MAX_CHARS) {
            return content.trim();
        }
        
        // Tomar los primeros SUMMARY_MAX_CHARS caracteres y cortar en la última palabra completa
        String truncated = content.substring(0, SUMMARY_MAX_CHARS);
        int lastSpace = truncated.lastIndexOf(' ');
        
        if (lastSpace > 0) {
            truncated = truncated.substring(0, lastSpace);
        }
        
        return truncated.trim() + "...";
    }

}
