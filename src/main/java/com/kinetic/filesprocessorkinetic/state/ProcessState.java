package com.kinetic.filesprocessorkinetic.state;

import com.kinetic.filesprocessorkinetic.domain.ProcessEntity;
import com.kinetic.filesprocessorkinetic.dto.StartProcessRequest;
import com.kinetic.filesprocessorkinetic.strategy.ProcessAsyncExecutor;

/**
 * Patrón State - Interfaz que define las transiciones posibles de un proceso
 */
public interface ProcessState {
    
    /**
     * Intenta pausar el proceso
     * @param process La entidad del proceso
     * @return El nuevo estado después de pausar
     * @throws IllegalStateException si la transición no es válida
     */
    ProcessState pause(ProcessEntity process);
    
    /**
     * Intenta resumir el proceso
     * @param process La entidad del proceso
     * @param request Datos necesarios para reiniciar el procesamiento
     * @param asyncExecutor Ejecutor asíncrono para reiniciar workers
     * @return El nuevo estado después de resumir
     * @throws IllegalStateException si la transición no es válida
     */
    ProcessState resume(ProcessEntity process, StartProcessRequest request, ProcessAsyncExecutor asyncExecutor);
    
    /**
     * Intenta detener el proceso
     * @param process La entidad del proceso
     * @param asyncExecutor Ejecutor asíncrono para interrumpir threads
     * @return El nuevo estado después de detener
     * @throws IllegalStateException si la transición no es válida
     */
    ProcessState stop(ProcessEntity process, ProcessAsyncExecutor asyncExecutor);
    
    /**
     * Marca el proceso como completado
     * @param process La entidad del proceso
     * @return El nuevo estado después de completar
     * @throws IllegalStateException si la transición no es válida
     */
    ProcessState complete(ProcessEntity process);
    
    /**
     * Marca el proceso como fallido
     * @param process La entidad del proceso
     * @param errorMessage Mensaje de error
     * @return El nuevo estado después de fallar
     * @throws IllegalStateException si la transición no es válida
     */
    ProcessState fail(ProcessEntity process, String errorMessage);
    
    /**
     * Obtiene el nombre del estado
     */
    String getStateName();
    
    /**
     * Verifica si se puede hacer la transición a pause
     */
    boolean canPause();
    
    /**
     * Verifica si se puede hacer la transición a resume
     */
    boolean canResume();
    
    /**
     * Verifica si se puede hacer la transición a stop
     */
    boolean canStop();
}
