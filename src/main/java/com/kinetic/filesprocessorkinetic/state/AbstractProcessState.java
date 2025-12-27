package com.kinetic.filesprocessorkinetic.state;

import com.kinetic.filesprocessorkinetic.domain.ProcessEntity;
import com.kinetic.filesprocessorkinetic.dto.StartProcessRequest;
import com.kinetic.filesprocessorkinetic.exception.InvalidRequestException;
import com.kinetic.filesprocessorkinetic.strategy.ProcessAsyncExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Clase base abstracta para los estados del proceso
 * Implementa comportamiento por defecto (lanzar excepción para transiciones no válidas)
 */
public abstract class AbstractProcessState implements ProcessState {
    
    protected static final Logger log = LoggerFactory.getLogger(AbstractProcessState.class);
    
    @Override
    public ProcessState pause(ProcessEntity process) {
        throw new InvalidRequestException(
            String.format("Cannot pause a process in %s state", getStateName())
        );
    }
    
    @Override
    public ProcessState resume(ProcessEntity process, StartProcessRequest request, ProcessAsyncExecutor asyncExecutor) {
        throw new InvalidRequestException(
            String.format("Cannot resume a process in %s state", getStateName())
        );
    }
    
    @Override
    public ProcessState stop(ProcessEntity process, ProcessAsyncExecutor asyncExecutor) {
        throw new InvalidRequestException(
            String.format("Cannot stop a process in %s state", getStateName())
        );
    }
    
    @Override
    public ProcessState complete(ProcessEntity process) {
        throw new InvalidRequestException(
            String.format("Cannot complete a process in %s state", getStateName())
        );
    }
    
    @Override
    public ProcessState fail(ProcessEntity process, String errorMessage) {
        throw new InvalidRequestException(
            String.format("Cannot fail a process in %s state", getStateName())
        );
    }
    
    @Override
    public boolean canPause() {
        return false;
    }
    
    @Override
    public boolean canResume() {
        return false;
    }
    
    @Override
    public boolean canStop() {
        return false;
    }
}
