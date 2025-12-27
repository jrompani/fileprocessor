package com.kinetic.filesprocessorkinetic.state;

import com.kinetic.filesprocessorkinetic.domain.ProcessEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import com.kinetic.filesprocessorkinetic.dto.StartProcessRequest;
import com.kinetic.filesprocessorkinetic.strategy.ProcessAsyncExecutor;

/**
 * Estado STOPPED - El proceso fue detenido manualmente
 */
public class StoppedState extends AbstractProcessState {
    
    private final StateContext context;
    
    public StoppedState(StateContext context) {
        this.context = context;
    }
    
    @Override
    public ProcessState resume(ProcessEntity process, StartProcessRequest request, ProcessAsyncExecutor asyncExecutor) {
        log.info("▶️  Resuming stopped process: {}", process.getId());
        log.info("📊 Current process state - ID: {} | Status: {} | Progress: {}% ({}/{})", 
                process.getId(), getStateName(), process.getProgress(), 
                process.getProcessedFiles(), process.getTotalFiles());
        
        log.info("📝 Changing process {} status: {} -> {}", 
                process.getId(), getStateName(), "RUNNING");
        
        context.getProcessRepository().updateStatus(process.getId(), ProcessStatus.RUNNING);
        log.info("💾 Process {} status persisted to database: {}", 
                process.getId(), ProcessStatus.RUNNING);
        
        log.info("🔄 Restarting workers for process {} with fileType: {}, inputFolder: {}", 
                process.getId(), request.fileType(), request.inputFolder());
        asyncExecutor.execute(process.getId(), request);
        
        log.info("✅ Process {} resumed successfully with workers restarted", process.getId());
        
        return new RunningState(context);
    }
    
    @Override
    public boolean canResume() {
        return true;
    }
    
    @Override
    public String getStateName() {
        return "STOPPED";
    }
}
