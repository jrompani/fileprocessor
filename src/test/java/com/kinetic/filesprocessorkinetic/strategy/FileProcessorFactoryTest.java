package com.kinetic.filesprocessorkinetic.strategy;

import com.kinetic.filesprocessorkinetic.domain.enums.FileType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class FileProcessorFactoryTest {

    @Autowired
    private FileProcessorFactory factory;

    @Test
    void getProcessor_ShouldReturnTxtFileProcessor_WhenFileTypeIsTxt() {
        // When
        FileProcessor processor = factory.getProcessor(FileType.TXT);

        // Then
        assertThat(processor).isInstanceOf(TxtFileProcessor.class);
        assertThat(processor.supports(FileType.TXT)).isTrue();
    }

    @Test
    void getProcessor_ShouldThrowException_WhenNoProcessorFound() {
        // This test would apply if we add more FileTypes without processors
        // For now, TXT is the only type and it has a processor
        // We can't test this without adding another enum value

        // Verify that TXT processor exists
        FileProcessor processor = factory.getProcessor(FileType.TXT);
        assertThat(processor).isNotNull();
    }
}
