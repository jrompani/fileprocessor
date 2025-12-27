package com.kinetic.filesprocessorkinetic.state;

import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import com.kinetic.filesprocessorkinetic.repository.ProcessRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class StateFactoryTest {

    @Mock
    private ProcessRepository processRepository;

    private StateFactory factory;

    @BeforeEach
    void setUp() {
        StateContext context = new StateContext(processRepository);
        factory = new StateFactory(context);
    }

    @Test
    void createState_ShouldReturnPendingState_WhenStatusIsPending() {
        // When
        ProcessState state = factory.createState(ProcessStatus.PENDING);

        // Then
        assertThat(state).isInstanceOf(PendingState.class);
    }

    @Test
    void createState_ShouldReturnRunningState_WhenStatusIsRunning() {
        // When
        ProcessState state = factory.createState(ProcessStatus.RUNNING);

        // Then
        assertThat(state).isInstanceOf(RunningState.class);
    }

    @Test
    void createState_ShouldReturnPausedState_WhenStatusIsPaused() {
        // When
        ProcessState state = factory.createState(ProcessStatus.PAUSED);

        // Then
        assertThat(state).isInstanceOf(PausedState.class);
    }

    @Test
    void createState_ShouldReturnStoppedState_WhenStatusIsStopped() {
        // When
        ProcessState state = factory.createState(ProcessStatus.STOPPED);

        // Then
        assertThat(state).isInstanceOf(StoppedState.class);
    }

    @Test
    void createState_ShouldReturnCompletedState_WhenStatusIsCompleted() {
        // When
        ProcessState state = factory.createState(ProcessStatus.COMPLETED);

        // Then
        assertThat(state).isInstanceOf(CompletedState.class);
    }

    @Test
    void createState_ShouldReturnFailedState_WhenStatusIsFailed() {
        // When
        ProcessState state = factory.createState(ProcessStatus.FAILED);

        // Then
        assertThat(state).isInstanceOf(FailedState.class);
    }
}
