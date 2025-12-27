package com.kinetic.filesprocessorkinetic.state;

import com.kinetic.filesprocessorkinetic.repository.ProcessRepository;
import org.springframework.stereotype.Component;

/**
 * Contexto que contiene las dependencias necesarias para los estados
 */
@Component
public class StateContext {
    
    private final ProcessRepository processRepository;
    
    public StateContext(ProcessRepository processRepository) {
        this.processRepository = processRepository;
    }
    
    public ProcessRepository getProcessRepository() {
        return processRepository;
    }
}
