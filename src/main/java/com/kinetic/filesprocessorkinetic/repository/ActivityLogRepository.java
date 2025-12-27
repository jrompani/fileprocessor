package com.kinetic.filesprocessorkinetic.repository;

import com.kinetic.filesprocessorkinetic.domain.ActivityLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ActivityLogRepository
        extends JpaRepository<ActivityLogEntity, UUID> {
}
