package com.kinetic.filesprocessorkinetic.repository;

import com.kinetic.filesprocessorkinetic.domain.ProcessResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProcessResultRepository
        extends JpaRepository<ProcessResultEntity, UUID> {
    
    List<ProcessResultEntity> findByProcessId(UUID processId);
}
