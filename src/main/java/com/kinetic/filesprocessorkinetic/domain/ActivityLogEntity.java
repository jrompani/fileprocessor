package com.kinetic.filesprocessorkinetic.domain;

import com.kinetic.filesprocessorkinetic.domain.enums.ActivityType;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "activity_logs")
public class ActivityLogEntity {

    @Id
    @GeneratedValue
    private UUID id;

    private UUID processId;

    @Enumerated(EnumType.STRING)
    private ActivityType type;

    private String message;

    private Instant timestamp;

    protected ActivityLogEntity() {
        // requerido por JPA
    }

    private ActivityLogEntity(
            UUID processId,
            ActivityType type,
            String message,
            Instant timestamp
    ) {
        this.processId = processId;
        this.type = type;
        this.message = message;
        this.timestamp = timestamp;
    }

    public static ActivityLogEntity of(
            UUID processId,
            ActivityType type,
            String message
    ) {
        return new ActivityLogEntity(
                processId,
                type,
                message,
                Instant.now()
        );
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getProcessId() {
        return processId;
    }

    public void setProcessId(UUID processId) {
        this.processId = processId;
    }

    public ActivityType getType() {
        return type;
    }

    public void setType(ActivityType type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    // getters y setters
}
