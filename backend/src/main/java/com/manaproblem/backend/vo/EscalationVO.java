
package com.manaproblem.backend.vo;

import java.time.LocalDateTime;

public class EscalationVO {

    private Long id;
    private Integer grievanceId;
    private Long fromEmployeeProfileId;
    private Long toEmployeeProfileId;
    private Integer escalationLevel;
    private String escalationReason;
    private String escalationStatus;
    private Long escalatedByUserId;
    private LocalDateTime escalatedAt;
    private LocalDateTime resolvedAt;
    private String remarks;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getGrievanceId() { return grievanceId; }
    public void setGrievanceId(Integer grievanceId) { this.grievanceId = grievanceId; }

    public Long getFromEmployeeProfileId() { return fromEmployeeProfileId; }
    public void setFromEmployeeProfileId(Long fromEmployeeProfileId) { this.fromEmployeeProfileId = fromEmployeeProfileId; }

    public Long getToEmployeeProfileId() { return toEmployeeProfileId; }
    public void setToEmployeeProfileId(Long toEmployeeProfileId) { this.toEmployeeProfileId = toEmployeeProfileId; }

    public Integer getEscalationLevel() { return escalationLevel; }
    public void setEscalationLevel(Integer escalationLevel) { this.escalationLevel = escalationLevel; }

    public String getEscalationReason() { return escalationReason; }
    public void setEscalationReason(String escalationReason) { this.escalationReason = escalationReason; }

    public String getEscalationStatus() { return escalationStatus; }
    public void setEscalationStatus(String escalationStatus) { this.escalationStatus = escalationStatus; }

    public Long getEscalatedByUserId() { return escalatedByUserId; }
    public void setEscalatedByUserId(Long escalatedByUserId) { this.escalatedByUserId = escalatedByUserId; }

    public LocalDateTime getEscalatedAt() { return escalatedAt; }
    public void setEscalatedAt(LocalDateTime escalatedAt) { this.escalatedAt = escalatedAt; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
