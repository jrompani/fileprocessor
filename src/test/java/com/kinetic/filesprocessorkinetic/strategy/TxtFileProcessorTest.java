package com.kinetic.filesprocessorkinetic.strategy;

import com.kinetic.filesprocessorkinetic.domain.ProcessResultEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.FileType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class TxtFileProcessorTest {

    private TxtFileProcessor processor;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        processor = new TxtFileProcessor();
    }

    @Test
    void supports_ShouldReturnTrue_ForTxtFileType() {
        assertThat(processor.supports(FileType.TXT)).isTrue();
    }

    @Test
    void process_ShouldCalculateBasicStatistics() throws IOException {
        // Given
        String content = "Este es un archivo de prueba.\n" +
                        "Tiene múltiples líneas de texto.\n" +
                        "Para verificar el procesamiento.";
        
        Path testFile = tempDir.resolve("test.txt");
        Files.writeString(testFile, content);

        // When
        ProcessResultEntity result = processor.process(testFile);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getFileName()).isEqualTo("test.txt");
        assertThat(result.getTotalLines()).isEqualTo(3);
        assertThat(result.getTotalWords()).isGreaterThan(0);
        assertThat(result.getTotalCharacters()).isEqualTo(content.length());
    }

    @Test
    void process_ShouldIdentifyMostFrequentWords() throws IOException {
        // Given
        String content = "programación programación código código código " +
                        "desarrollo desarrollo desarrollo desarrollo " +
                        "software software software software software";
        
        Path testFile = tempDir.resolve("frequency.txt");
        Files.writeString(testFile, content);

        // When
        ProcessResultEntity result = processor.process(testFile);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getMostFrequentWords()).isNotEmpty();
        assertThat(result.getMostFrequentWords().get(0)).isEqualTo("software");
        assertThat(result.getMostFrequentWords().get(1)).isEqualTo("desarrollo");
    }

    @Test
    void process_ShouldFilterStopWords() throws IOException {
        // Given
        String content = "el la de que y a en un ser se " +
                        "importante documento relevante análisis";
        
        Path testFile = tempDir.resolve("stopwords.txt");
        Files.writeString(testFile, content);

        // When
        ProcessResultEntity result = processor.process(testFile);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getMostFrequentWords())
                .doesNotContain("el", "la", "de", "que", "y", "a", "en", "un", "ser", "se");
        assertThat(result.getMostFrequentWords())
                .contains("importante", "documento", "relevante", "análisis");
    }

    @Test
    void process_ShouldHandleEmptyFile() throws IOException {
        // Given
        Path emptyFile = tempDir.resolve("empty.txt");
        Files.writeString(emptyFile, "");

        // When
        ProcessResultEntity result = processor.process(emptyFile);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getTotalLines()).isEqualTo(0);
        assertThat(result.getTotalWords()).isEqualTo(0);
        assertThat(result.getTotalCharacters()).isEqualTo(0);
    }

    @Test
    void process_ShouldHandleFileWithOnlySpaces() throws IOException {
        // Given
        Path spacesFile = tempDir.resolve("spaces.txt");
        Files.writeString(spacesFile, "     \n    \n   ");

        // When
        ProcessResultEntity result = processor.process(spacesFile);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getTotalWords()).isEqualTo(0);
    }

    @Test
    void process_ShouldReturnFailure_WhenFileNotFound() {
        // Given
        Path nonExistentFile = tempDir.resolve("nonexistent.txt");

        // When
        ProcessResultEntity result = processor.process(nonExistentFile);

        // Then
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrorMessage()).isNotNull();
    }

    @Test
    void process_ShouldHandleSpecialCharacters() throws IOException {
        // Given
        String content = "Programación en español: ñ, á, é, í, ó, ú. " +
                        "Símbolos: @#$%&*(){}[]";
        
        Path testFile = tempDir.resolve("special.txt");
        Files.writeString(testFile, content);

        // When
        ProcessResultEntity result = processor.process(testFile);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getTotalCharacters()).isGreaterThan(0);
        assertThat(result.getMostFrequentWords()).contains("programación", "español");
    }

    @Test
    void process_ShouldIgnoreShortWords() throws IOException {
        // Given
        String content = "a de el un programación desarrollo software código";
        Path testFile = tempDir.resolve("short.txt");
        Files.writeString(testFile, content);

        // When
        ProcessResultEntity result = processor.process(testFile);

        // Then
        assertThat(result.isSuccess()).isTrue();
        // Words with <= 2 characters should be filtered
        assertThat(result.getMostFrequentWords())
                .doesNotContain("a", "de", "el", "un");
        assertThat(result.getMostFrequentWords())
                .contains("programación", "desarrollo", "software", "código");
    }
}
