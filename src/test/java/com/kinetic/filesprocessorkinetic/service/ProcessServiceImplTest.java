package com.kinetic.filesprocessorkinetic.service;

import com.kinetic.filesprocessorkinetic.domain.ProcessEntity;
import com.kinetic.filesprocessorkinetic.domain.ProcessResultEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.FileType;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import com.kinetic.filesprocessorkinetic.dto.*;
import com.kinetic.filesprocessorkinetic.exception.ProcessNotFoundException;
import com.kinetic.filesprocessorkinetic.repository.ProcessRepository;
import com.kinetic.filesprocessorkinetic.repository.ProcessResultRepository;
import com.kinetic.filesprocessorkinetic.service.impl.ProcessServiceImpl;
import com.kinetic.filesprocessorkinetic.state.ProcessState;
import com.kinetic.filesprocessorkinetic.state.StateFactory;
import com.kinetic.filesprocessorkinetic.strategy.ProcessAsyncExecutor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessServiceImplTest {

    @Mock
    private ProcessRepository processRepository;

    @Mock
    private ProcessResultRepository resultRepository;

    @Mock
    private ProcessAsyncExecutor asyncExecutor;

    @Mock
    private StateFactory stateFactory;

    @InjectMocks
    private ProcessServiceImpl processService;

    private UUID processId;
    private ProcessEntity processEntity;

    @BeforeEach
    void setUp() {
        processId = UUID.randomUUID();
        processEntity = new ProcessEntity();
        processEntity.setId(processId);
        processEntity.setStatus(ProcessStatus.RUNNING);
        processEntity.setStartedAt(Instant.now());
        processEntity.setTotalFiles(10);
        processEntity.setProcessedFiles(5);
        processEntity.setProgress(50);
    }

    @Test
    void start_ShouldCreateProcessAndStartExecution() {
        // Given
        StartProcessRequest request = new StartProcessRequest(FileType.TXT, "input");
        when(processRepository.save(any(ProcessEntity.class))).thenAnswer(invocation -> {
            ProcessEntity entity = invocation.getArgument(0);
            entity.setId(processId);
            return entity;
        });

        // When
        StartProcessResponse response = processService.start(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.processId()).isEqualTo(processId);
        assertThat(response.status()).isEqualTo(ProcessStatus.PENDING);
        assertThat(response.message()).contains("started successfully");

        verify(processRepository).save(any(ProcessEntity.class));
        verify(asyncExecutor).execute(eq(processId), eq(request));
    }

    @Test
    void status_ShouldReturnProcessStatus_WhenProcessExists() {
        // Given
        when(processRepository.findById(processId)).thenReturn(Optional.of(processEntity));
        when(resultRepository.findByProcessId(processId)).thenReturn(List.of());

        // When
        ProcessStatusResponse response = processService.status(processId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getProcessId()).isEqualTo(processId);
        assertThat(response.getStatus()).isEqualTo(ProcessStatus.RUNNING);
        assertThat(response.getProgress()).isNotNull();
        assertThat(response.getProgress().getPercentage()).isEqualTo(50);
        assertThat(response.getProgress().getProcessedFiles()).isEqualTo(5);
        assertThat(response.getProgress().getTotalFiles()).isEqualTo(10);
        assertThat(response.getResults()).isNotNull();

        verify(processRepository).findById(processId);
        verify(resultRepository).findByProcessId(processId);
    }

    @Test
    void status_ShouldThrowException_WhenProcessNotFound() {
        // Given
        when(processRepository.findById(processId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> processService.status(processId))
                .isInstanceOf(ProcessNotFoundException.class);

        verify(processRepository).findById(processId);
    }

    @Test
    void stop_ShouldUpdateStatusAndInterruptThread() {
        // Given
        processEntity.setStatus(ProcessStatus.RUNNING);
        when(processRepository.findById(processId)).thenReturn(Optional.of(processEntity));
        
        // Mock ProcessState para evitar NullPointerException
        ProcessState mockState = mock(ProcessState.class);
        when(stateFactory.createState(ProcessStatus.RUNNING)).thenReturn(mockState);

        // When
        StopProcessResponse response = processService.stop(processId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.processId()).isEqualTo(processId);
        
        verify(mockState).stop(processEntity, asyncExecutor);
    }

    @Test
    void stop_ShouldThrowException_WhenProcessNotFound() {
        // Given
        when(processRepository.findById(processId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> processService.stop(processId))
                .isInstanceOf(ProcessNotFoundException.class);

        verify(processRepository).findById(processId);
        verify(processRepository, never()).updateStatus(any(), any());
    }

    @Test
    void list_ShouldReturnAllProcesses() {
        // Given
        ProcessEntity process1 = new ProcessEntity();
        process1.setId(UUID.randomUUID());
        process1.setStatus(ProcessStatus.COMPLETED);
        process1.setProgress(100);

        ProcessEntity process2 = new ProcessEntity();
        process2.setId(UUID.randomUUID());
        process2.setStatus(ProcessStatus.RUNNING);
        process2.setProgress(50);

        when(processRepository.findAll()).thenReturn(Arrays.asList(process1, process2));

        // When
        List<ProcessListResponse> response = processService.list();

        // Then
        assertThat(response).hasSize(2);
        assertThat(response.get(0).status()).isEqualTo(ProcessStatus.COMPLETED);
        assertThat(response.get(1).status()).isEqualTo(ProcessStatus.RUNNING);

        verify(processRepository).findAll();
    }

    @Test
    void results_ShouldReturnProcessResults_WhenProcessExists() {
        // Given
        when(processRepository.findById(processId)).thenReturn(Optional.of(processEntity));

        ProcessResultEntity result1 = ProcessResultEntity.success(
                "doc1.txt", 100, 500, 2500,
                Arrays.asList("palabra", "texto", "archivo")
        );
        result1.setProcessId(processId);

        ProcessResultEntity result2 = ProcessResultEntity.success(
                "doc2.txt", 150, 700, 3500,
                Arrays.asList("dato", "información", "sistema")
        );
        result2.setProcessId(processId);

        when(resultRepository.findByProcessId(processId))
                .thenReturn(Arrays.asList(result1, result2));

        // When
        ProcessResultsResponse response = processService.results(processId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.files()).hasSize(2);
        assertThat(response.files().get(0).fileName()).isEqualTo("doc1.txt");
        assertThat(response.files().get(0).totalWords()).isEqualTo(500);
        assertThat(response.files().get(1).fileName()).isEqualTo("doc2.txt");

        verify(processRepository).findById(processId);
        verify(resultRepository).findByProcessId(processId);
    }

    @Test
    void results_ShouldHandleFailedFiles() {
        // Given
        when(processRepository.findById(processId)).thenReturn(Optional.of(processEntity));

        ProcessResultEntity successResult = ProcessResultEntity.success(
                "doc1.txt", 100, 500, 2500,
                Arrays.asList("palabra")
        );

        ProcessResultEntity failedResult = ProcessResultEntity.failure(
                "doc2.txt", "File not found"
        );

        when(resultRepository.findByProcessId(processId))
                .thenReturn(Arrays.asList(successResult, failedResult));

        // When
        ProcessResultsResponse response = processService.results(processId);

        // Then
        assertThat(response.files()).hasSize(2);
        assertThat(response.files().get(0).success()).isTrue();
        assertThat(response.files().get(1).success()).isFalse();
        assertThat(response.files().get(1).errorMessage()).isEqualTo("File not found");
    }
}
