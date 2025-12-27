package com.kinetic.filesprocessorkinetic.state;

import com.kinetic.filesprocessorkinetic.domain.ProcessEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import com.kinetic.filesprocessorkinetic.strategy.ProcessAsyncExecutor;
import com.kinetic.filesprocessorkinetic.dto.StartProcessRequest;

/**
 * Estado PENDING - El proceso ha sido creado pero aún no ha iniciado
 */
public class PendingState extends AbstractProcessState {
    
    private final StateContext context;
    
    public PendingState(StateContext context) {
        this.context = context;
    }
    
    @Override
    public ProcessState stop(ProcessEntity process, ProcessAsyncExecutor asyncExecutor) {
        log.info("📝 Changing process {} status: {} -> {}", 
                process.getId(), getStateName(), "STOPPED");
        
        context.getProcessRepository().updateStatus(process.getId(), ProcessStatus.STOPPED);
        log.info("💾 Process {} status persisted to database: {}", 
                process.getId(), ProcessStatus.STOPPED);
        
        return new StoppedState(context);
    }
    
    @Override
    public boolean canStop() {
        return true;
    }
    
    @Override
    public String getStateName() {
        return "PENDING";
    }
}
