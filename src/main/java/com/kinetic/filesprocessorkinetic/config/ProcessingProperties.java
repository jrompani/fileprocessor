package com.kinetic.filesprocessorkinetic.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "processing")
public class ProcessingProperties {

    private int numberOfWorkers = 3;
    private long fileProcessingDelayMs = 5000;
    private int queueCapacity = 1000;

    public int getNumberOfWorkers() {
        return numberOfWorkers;
    }

    public void setNumberOfWorkers(int numberOfWorkers) {
        this.numberOfWorkers = numberOfWorkers;
    }

    public long getFileProcessingDelayMs() {
        return fileProcessingDelayMs;
    }

    public void setFileProcessingDelayMs(long fileProcessingDelayMs) {
        this.fileProcessingDelayMs = fileProcessingDelayMs;
    }

    public int getQueueCapacity() {
        return queueCapacity;
    }

    public void setQueueCapacity(int queueCapacity) {
        this.queueCapacity = queueCapacity;
    }
}
