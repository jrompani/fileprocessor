package com.kinetic.filesprocessorkinetic.dto;

import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;

import java.util.UUID;

public record StartProcessResponse(
        UUID processId,
        ProcessStatus status,
        String message
) {}
