package com.kinetic.filesprocessorkinetic.state;

/**
 * Estado COMPLETED - El proceso terminó exitosamente
 * Estado final, no permite transiciones
 */
public class CompletedState extends AbstractProcessState {
    
    private final StateContext context;
    
    public CompletedState(StateContext context) {
        this.context = context;
    }
    
    @Override
    public String getStateName() {
        return "COMPLETED";
    }
}
