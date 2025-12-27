package com.kinetic.filesprocessorkinetic.domain;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "process_results")
public class ProcessResultEntity {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID processId;

    private String fileName;

    private long totalLines;
    private long totalWords;
    private long totalCharacters;

    @ElementCollection
    @CollectionTable(name = "frequent_words", joinColumns = @JoinColumn(name = "result_id"))
    @Column(name = "word")
    private List<String> mostFrequentWords = new ArrayList<>();

    private boolean success;
    private String errorMessage;

    protected ProcessResultEntity() {
        // requerido por JPA
    }

    private ProcessResultEntity(
            String fileName,
            long totalLines,
            long totalWords,
            long totalCharacters,
            List<String> mostFrequentWords,
            boolean success,
            String errorMessage
    ) {
        this.fileName = fileName;
        this.totalLines = totalLines;
        this.totalWords = totalWords;
        this.totalCharacters = totalCharacters;
        this.mostFrequentWords = mostFrequentWords != null ? mostFrequentWords : new ArrayList<>();
        this.success = success;
        this.errorMessage = errorMessage;
    }

    /* ========= FACTORY METHODS ========= */

    public static ProcessResultEntity success(
            String fileName,
            long totalLines,
            long totalWords,
            long totalCharacters,
            List<String> mostFrequentWords
    ) {
        return new ProcessResultEntity(
                fileName,
                totalLines,
                totalWords,
                totalCharacters,
                mostFrequentWords,
                true,
                null
        );
    }

    public static ProcessResultEntity failure(
            String fileName,
            String errorMessage
    ) {
        return new ProcessResultEntity(
                fileName,
                0,
                0,
                0,
                new ArrayList<>(),
                false,
                errorMessage
        );
    }

    /* ========= GETTERS / SETTERS ========= */

    public UUID getId() {
        return id;
    }

    public UUID getProcessId() {
        return processId;
    }

    public void setProcessId(UUID processId) {
        this.processId = processId;
    }

    public String getFileName() {
        return fileName;
    }

    public long getTotalLines() {
        return totalLines;
    }

    public long getTotalWords() {
        return totalWords;
    }

    public long getTotalCharacters() {
        return totalCharacters;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public List<String> getMostFrequentWords() {
        return mostFrequentWords;
    }
}
