package com.kinetic.filesprocessorkinetic.repository;

import com.kinetic.filesprocessorkinetic.domain.ProcessEntity;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface ProcessRepository extends JpaRepository<ProcessEntity, UUID> {

    @Query("SELECT p.status FROM ProcessEntity p WHERE p.id = :processId")
    ProcessStatus findStatusById(UUID processId);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE ProcessEntity p SET p.status = :status WHERE p.id = :processId")
    void updateStatus(UUID processId, ProcessStatus status);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE ProcessEntity p SET p.processedFiles = :processedFiles, p.progress = :progress WHERE p.id = :processId")
    void updateProgress(UUID processId, int processedFiles, int progress);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE ProcessEntity p SET p.totalFiles = :totalFiles WHERE p.id = :processId")
    void updateTotalFiles(UUID processId, int totalFiles);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE ProcessEntity p SET p.status = :status, p.finishedAt = :finishedAt WHERE p.id = :processId")
    void updateStatusAndFinishedAt(UUID processId, ProcessStatus status, Instant finishedAt);
}
