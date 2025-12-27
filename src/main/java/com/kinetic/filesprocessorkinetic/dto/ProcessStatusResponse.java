package com.kinetic.filesprocessorkinetic.dto;

import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class ProcessStatusResponse {

    private UUID processId;
    private ProcessStatus status;
    private ProgressInfo progress;
    private Instant startedAt;
    private Instant finishedAt;
    private Instant estimatedCompletion;
    private ResultsSummary results;

    public ProcessStatusResponse(
            UUID processId,
            ProcessStatus status,
            ProgressInfo progress,
            Instant startedAt,
            Instant finishedAt,
            Instant estimatedCompletion,
            ResultsSummary results
    ) {
        this.processId = processId;
        this.status = status;
        this.progress = progress;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
        this.estimatedCompletion = estimatedCompletion;
        this.results = results;
    }

    public static class ProgressInfo {
        private int totalFiles;
        private int processedFiles;
        private int percentage;

        public ProgressInfo(int totalFiles, int processedFiles, int percentage) {
            this.totalFiles = totalFiles;
            this.processedFiles = processedFiles;
            this.percentage = percentage;
        }

        public int getTotalFiles() { return totalFiles; }
        public int getProcessedFiles() { return processedFiles; }
        public int getPercentage() { return percentage; }
    }

    public static class ResultsSummary {
        private long totalWords;
        private long totalLines;
        private List<String> mostFrequentWords;
        private List<String> filesProcessed;

        public ResultsSummary(long totalWords, long totalLines, List<String> mostFrequentWords, List<String> filesProcessed) {
            this.totalWords = totalWords;
            this.totalLines = totalLines;
            this.mostFrequentWords = mostFrequentWords;
            this.filesProcessed = filesProcessed;
        }

        public long getTotalWords() { return totalWords; }
        public long getTotalLines() { return totalLines; }
        public List<String> getMostFrequentWords() { return mostFrequentWords; }
        public List<String> getFilesProcessed() { return filesProcessed; }
    }

    public UUID getProcessId() { return processId; }
    public ProcessStatus getStatus() { return status; }
    public ProgressInfo getProgress() { return progress; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public Instant getEstimatedCompletion() { return estimatedCompletion; }
    public ResultsSummary getResults() { return results; }
}