package com.kinetic.filesprocessorkinetic.state;

import com.kinetic.filesprocessorkinetic.domain.ProcessEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import com.kinetic.filesprocessorkinetic.dto.StartProcessRequest;
import com.kinetic.filesprocessorkinetic.strategy.ProcessAsyncExecutor;

import java.time.Instant;

/**
 * Estado RUNNING - El proceso está ejecutándose activamente
 */
public class RunningState extends AbstractProcessState {
    
    private final StateContext context;
    
    public RunningState(StateContext context) {
        this.context = context;
    }
    
    @Override
    public ProcessState pause(ProcessEntity process) {
        log.info("⏸️  Pausing process: {}", process.getId());
        log.info("📝 Changing process {} status: {} -> {}", 
                process.getId(), getStateName(), "PAUSED");
        
        context.getProcessRepository().updateStatus(process.getId(), ProcessStatus.PAUSED);
        log.info("💾 Process {} status persisted to database: {} | Workers will finish current file", 
                process.getId(), ProcessStatus.PAUSED);
        
        return new PausedState(context);
    }
    
    @Override
    public ProcessState stop(ProcessEntity process, ProcessAsyncExecutor asyncExecutor) {
        log.info("🛑 Stopping process: {}", process.getId());
        log.info("📝 Changing process {} status: {} -> {}", 
                process.getId(), getStateName(), "STOPPED");
        
        context.getProcessRepository().updateStatus(process.getId(), ProcessStatus.STOPPED);
        
        boolean interrupted = asyncExecutor.interruptProcess(process.getId());
        if (interrupted) {
            log.info("Process thread interrupted successfully: {}", process.getId());
        }
        
        log.info("💾 Process {} status persisted to database: {}", 
                process.getId(), ProcessStatus.STOPPED);
        
        return new StoppedState(context);
    }
    
    @Override
    public ProcessState complete(ProcessEntity process) {
        log.info("📝 Changing process {} status: {} -> {}", 
                process.getId(), getStateName(), "COMPLETED");
        
        context.getProcessRepository().updateStatusAndFinishedAt(
                process.getId(),
                ProcessStatus.COMPLETED,
                Instant.now()
        );
        log.info("💾 Process {} status persisted to database: {} | Finished at: {}", 
                process.getId(), ProcessStatus.COMPLETED, Instant.now());
        
        return new CompletedState(context);
    }
    
    @Override
    public ProcessState fail(ProcessEntity process, String errorMessage) {
        log.error("❌ Process {} failed: {}", process.getId(), errorMessage);
        log.info("📝 Changing process {} status to {} due to error: {}", 
                process.getId(), "FAILED", errorMessage);
        
        context.getProcessRepository().updateStatus(process.getId(), ProcessStatus.FAILED);
        log.info("💾 Process {} status persisted to database: {} | Error: {}", 
                process.getId(), ProcessStatus.FAILED, errorMessage);
        
        return new FailedState(context);
    }
    
    @Override
    public boolean canPause() {
        return true;
    }
    
    @Override
    public boolean canStop() {
        return true;
    }
    
    @Override
    public String getStateName() {
        return "RUNNING";
    }
}
