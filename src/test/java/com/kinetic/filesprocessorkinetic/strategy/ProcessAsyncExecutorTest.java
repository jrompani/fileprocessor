package com.kinetic.filesprocessorkinetic.strategy;

import com.kinetic.filesprocessorkinetic.config.ProcessingProperties;
import com.kinetic.filesprocessorkinetic.domain.ProcessEntity;
import com.kinetic.filesprocessorkinetic.domain.ProcessResultEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.FileType;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import com.kinetic.filesprocessorkinetic.dto.StartProcessRequest;
import com.kinetic.filesprocessorkinetic.repository.ActivityLogRepository;
import com.kinetic.filesprocessorkinetic.repository.ProcessRepository;
import com.kinetic.filesprocessorkinetic.repository.ProcessResultRepository;
import com.kinetic.filesprocessorkinetic.state.ProcessState;
import com.kinetic.filesprocessorkinetic.state.StateFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessAsyncExecutorTest {

    @Mock
    private ProcessRepository processRepository;

    @Mock
    private ProcessResultRepository resultRepository;

    @Mock
    private ActivityLogRepository activityLogRepository;

    @Mock
    private FileProcessorFactory processorFactory;

    @Mock
    private ProcessingProperties processingProperties;

    @Mock
    private StateFactory stateFactory;

    private ProcessAsyncExecutor executor;

    @TempDir
    Path tempDir;

    private UUID processId;
    private ProcessEntity processEntity;

    @BeforeEach
    void setUp() {
        executor = new ProcessAsyncExecutor(
                processRepository,
                resultRepository,
                activityLogRepository,
                processorFactory,
                processingProperties,
                stateFactory
        );

        processId = UUID.randomUUID();
        processEntity = new ProcessEntity();
        processEntity.setId(processId);
        processEntity.setStatus(ProcessStatus.PENDING);

        lenient().when(processingProperties.getNumberOfWorkers()).thenReturn(2);
        lenient().when(processingProperties.getFileProcessingDelayMs()).thenReturn(0L);
    }

    @Test
    void execute_ShouldProcessFiles_WithMultipleWorkers() throws IOException, InterruptedException {
        // Given
        Path file1 = tempDir.resolve("doc1.txt");
        Path file2 = tempDir.resolve("doc2.txt");
        Files.writeString(file1, "contenido 1");
        Files.writeString(file2, "contenido 2");

        StartProcessRequest request = new StartProcessRequest(FileType.TXT, tempDir.toString());

        when(processRepository.findById(processId)).thenReturn(Optional.of(processEntity));
        when(processRepository.findStatusById(processId))
                .thenReturn(ProcessStatus.RUNNING)
                .thenReturn(ProcessStatus.RUNNING);

        TxtFileProcessor fileProcessor = new TxtFileProcessor();
        when(processorFactory.getProcessor(FileType.TXT)).thenReturn(fileProcessor);

        // Mock ProcessState para complete()
        ProcessState mockState = mock(ProcessState.class);
        when(stateFactory.createState(ProcessStatus.RUNNING)).thenReturn(mockState);
        
        // When
        executor.execute(processId, request);

        // Then
        verify(processRepository).updateStatus(processId, ProcessStatus.RUNNING);
        verify(processRepository).updateTotalFiles(processId, 2);
        verify(processRepository, atLeastOnce()).updateProgress(eq(processId), anyInt(), anyInt());
        verify(resultRepository, times(2)).save(any(ProcessResultEntity.class));
        verify(mockState).complete(processEntity);
    }

    @Test
    void execute_ShouldHandleEmptyFolder() throws IOException {
        // Given
        StartProcessRequest request = new StartProcessRequest(FileType.TXT, tempDir.toString());

        when(processRepository.findById(processId)).thenReturn(Optional.of(processEntity));

        // When
        executor.execute(processId, request);

        // Then
        verify(processRepository).updateStatusAndFinishedAt(
                eq(processId),
                eq(ProcessStatus.COMPLETED),
                any(Instant.class)
        );
        verify(resultRepository, never()).save(any());
    }

    @Test
    void execute_ShouldStop_WhenStatusIsSTOPPED() throws IOException {
        // Given
        Path file1 = tempDir.resolve("doc1.txt");
        Files.writeString(file1, "contenido");

        StartProcessRequest request = new StartProcessRequest(FileType.TXT, tempDir.toString());

        when(processRepository.findById(processId)).thenReturn(Optional.of(processEntity));
        when(processRepository.findStatusById(processId)).thenReturn(ProcessStatus.STOPPED);

        TxtFileProcessor fileProcessor = new TxtFileProcessor();
        when(processorFactory.getProcessor(FileType.TXT)).thenReturn(fileProcessor);

        // When
        executor.execute(processId, request);

        // Then
        verify(processRepository).updateStatus(processId, ProcessStatus.RUNNING);
        verify(processRepository, never()).updateStatusAndFinishedAt(
                eq(processId),
                eq(ProcessStatus.COMPLETED),
                any()
        );
    }

    @Test
    void interruptProcess_ShouldReturnTrue_WhenThreadIsActive() throws InterruptedException {
        // Given
        Path file1 = tempDir.resolve("doc1.txt");
        try {
            Files.writeString(file1, "contenido");
        } catch (IOException e) {
            // ignore
        }

        StartProcessRequest request = new StartProcessRequest(FileType.TXT, tempDir.toString());

        when(processRepository.findById(processId)).thenReturn(Optional.of(processEntity));
        when(processRepository.findStatusById(processId)).thenReturn(ProcessStatus.RUNNING);
        when(processingProperties.getFileProcessingDelayMs()).thenReturn(10000L); // Long delay

        TxtFileProcessor fileProcessor = new TxtFileProcessor();
        when(processorFactory.getProcessor(FileType.TXT)).thenReturn(fileProcessor);

        // Start execution in background thread
        Thread executionThread = new Thread(() -> executor.execute(processId, request));
        executionThread.start();

        // Wait a bit for thread to register
        Thread.sleep(500);

        // When
        boolean interrupted = executor.interruptProcess(processId);

        // Then
        assertThat(interrupted).isTrue();

        executionThread.join(2000);
    }

    @Test
    void interruptProcess_ShouldReturnFalse_WhenNoActiveThread() {
        // When
        boolean interrupted = executor.interruptProcess(UUID.randomUUID());

        // Then
        assertThat(interrupted).isFalse();
    }
}
