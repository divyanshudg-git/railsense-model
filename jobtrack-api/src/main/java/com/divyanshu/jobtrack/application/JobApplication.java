package com.divyanshu.jobtrack.application;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import com.divyanshu.jobtrack.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "job_applications")
public class JobApplication {
    public enum Status { SAVED, APPLIED, OA, INTERVIEW, OFFER, REJECTED, WITHDRAWN }
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @Column(nullable = false, length = 160) private String company;
    @Column(name = "role_title", nullable = false, length = 160) private String roleTitle;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24) private Status status;
    @Column(name = "job_url", length = 2048) private String jobUrl;
    @Column(length = 4000) private String notes;
    @Column(name = "applied_at", nullable = false) private LocalDate appliedAt;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    protected JobApplication() {}
    public JobApplication(AppUser user, String company, String roleTitle, Status status, String jobUrl, String notes, LocalDate appliedAt) {
        this.id = UUID.randomUUID(); this.user = user; this.company = company; this.roleTitle = roleTitle;
        this.status = status; this.jobUrl = jobUrl; this.notes = notes; this.appliedAt = appliedAt;
        this.createdAt = OffsetDateTime.now(); this.updatedAt = this.createdAt;
    }
    public void update(String company, String roleTitle, Status status, String jobUrl, String notes, LocalDate appliedAt) {
        this.company = company; this.roleTitle = roleTitle; this.status = status; this.jobUrl = jobUrl; this.notes = notes; this.appliedAt = appliedAt;
    }
    @PreUpdate void beforeUpdate() { updatedAt = OffsetDateTime.now(); }
    public UUID getId() { return id; }
    public String getCompany() { return company; }
    public String getRoleTitle() { return roleTitle; }
    public Status getStatus() { return status; }
    public String getJobUrl() { return jobUrl; }
    public String getNotes() { return notes; }
    public LocalDate getAppliedAt() { return appliedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
