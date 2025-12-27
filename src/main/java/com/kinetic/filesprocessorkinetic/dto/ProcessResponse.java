package com.kinetic.filesprocessorkinetic.dto;

import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;

import java.util.UUID;

public record ProcessResponse(
        UUID processId,
        ProcessStatus status,
        int progress
) {}
