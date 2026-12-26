package com.divyanshu.jobtrack.application;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, UUID> {
    Page<JobApplication> findAllByUser_Id(UUID userId, Pageable pageable);
    Page<JobApplication> findAllByUser_IdAndStatus(UUID userId, JobApplication.Status status, Pageable pageable);
    Optional<JobApplication> findByIdAndUser_Id(UUID id, UUID userId);
}
