package com.kinetic.filesprocessorkinetic.dto;

import java.util.List;

public record ProcessResultsResponse(
        List<FileResult> files
) {
    public record FileResult(
            String fileName,
            boolean success,
            long totalLines,
            long totalWords,
            long totalCharacters,
            List<String> mostFrequentWords,
            String errorMessage
    ) {}
}
