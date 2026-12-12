
package com.manaproblem.backend.vo;

import java.time.LocalDateTime;

public class GrievanceAppealVO {

    private Long id;
    private Integer grievanceDatabaseId;
    private String grievanceId;
    private String citizenName;
    private String reason;
    private String status;
    private String adminRemarks;
    private String reviewedBy;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getGrievanceDatabaseId() { return grievanceDatabaseId; }
    public void setGrievanceDatabaseId(Integer id) { this.grievanceDatabaseId = id; }

    public String getGrievanceId() { return grievanceId; }
    public void setGrievanceId(String id) { this.grievanceId = id; }

    public String getCitizenName() { return citizenName; }
    public void setCitizenName(String name) { this.citizenName = name; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAdminRemarks() { return adminRemarks; }
    public void setAdminRemarks(String remarks) { this.adminRemarks = remarks; }

    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
}
