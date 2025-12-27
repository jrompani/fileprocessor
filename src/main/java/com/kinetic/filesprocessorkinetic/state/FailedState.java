package com.kinetic.filesprocessorkinetic.state;

/**
 * Estado FAILED - El proceso falló por un error
 * Estado final, no permite transiciones
 */
public class FailedState extends AbstractProcessState {
    
    private final StateContext context;
    
    public FailedState(StateContext context) {
        this.context = context;
    }
    
    @Override
    public String getStateName() {
        return "FAILED";
    }
}
