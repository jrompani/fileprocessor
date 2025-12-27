package com.kinetic.filesprocessorkinetic.dto;

import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;

import java.time.Instant;
import java.util.UUID;

public record ProcessListResponse(
        UUID processId,
        ProcessStatus status,
        int progress,
        int processedFiles,
        int totalFiles,
        Instant startedAt,
        Instant finishedAt
) {
}
