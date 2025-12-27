package com.kinetic.filesprocessorkinetic.dto;

import java.util.UUID;

public record StopProcessResponse(
        UUID processId,
        String message,
        boolean interrupted
) {
}
