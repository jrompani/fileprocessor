package com.kinetic.filesprocessorkinetic.state;

import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import org.springframework.stereotype.Component;

/**
 * Factory para crear instancias de estados según el ProcessStatus
 */
@Component
public class StateFactory {
    
    private final StateContext context;
    
    public StateFactory(StateContext context) {
        this.context = context;
    }
    
    /**
     * Crea una instancia del estado correspondiente al ProcessStatus
     */
    public ProcessState createState(ProcessStatus status) {
        return switch (status) {
            case PENDING -> new PendingState(context);
            case RUNNING -> new RunningState(context);
            case PAUSED -> new PausedState(context);
            case STOPPED -> new StoppedState(context);
            case COMPLETED -> new CompletedState(context);
            case FAILED -> new FailedState(context);
        };
    }
}
