package com.kinetic.filesprocessorkinetic.domain;

import java.time.Instant;
import java.util.UUID;

import com.kinetic.filesprocessorkinetic.domain.enums.FileType;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "processes")
public class ProcessEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Version
    private Long version;

    @Enumerated(EnumType.STRING)
    private ProcessStatus status;

    @Enumerated(EnumType.STRING)
    private FileType fileType;

    private String inputFolder;

    private Instant startedAt;
    private Instant finishedAt;

    private int totalFiles;
    private int processedFiles;
    private int progress; // 0 - 100

    public ProcessStatus getStatus() {
        return status;
    }

    public void setStatus(ProcessStatus status) {
        this.status = status;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(Instant finishedAt) {
        this.finishedAt = finishedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public int getTotalFiles() {
        return totalFiles;
    }

    public void setTotalFiles(int totalFiles) {
        this.totalFiles = totalFiles;
    }

    public int getProcessedFiles() {
        return processedFiles;
    }

    public void setProcessedFiles(int processedFiles) {
        this.processedFiles = processedFiles;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public FileType getFileType() {
        return fileType;
    }

    public void setFileType(FileType fileType) {
        this.fileType = fileType;
    }

    public String getInputFolder() {
        return inputFolder;
    }

    public void setInputFolder(String inputFolder) {
        this.inputFolder = inputFolder;
    }
}

