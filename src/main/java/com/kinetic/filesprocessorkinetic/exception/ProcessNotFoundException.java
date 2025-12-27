package com.kinetic.filesprocessorkinetic.exception;

import java.util.UUID;

public class ProcessNotFoundException extends RuntimeException {

    public ProcessNotFoundException(UUID processId) {
        super("Process not found with id: " + processId);
    }
}
