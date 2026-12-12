
package com.manaproblem.backend.vo;

import java.time.LocalDateTime;

public class ServiceRequestSlaVO {

    private Long id;
    private Long serviceRequestId;
    private String requestNumber;
    private String serviceName;
    private LocalDateTime startTime;
    private LocalDateTime dueTime;
    private LocalDateTime completedAt;
    private String status;
    private Integer escalationLevel;
    private LocalDateTime lastEscalatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getServiceRequestId() { return serviceRequestId; }
    public void setServiceRequestId(Long serviceRequestId) {
        this.serviceRequestId = serviceRequestId;
    }

    public String getRequestNumber() { return requestNumber; }
    public void setRequestNumber(String requestNumber) {
        this.requestNumber = requestNumber;
    }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getDueTime() { return dueTime; }
    public void setDueTime(LocalDateTime dueTime) { this.dueTime = dueTime; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getEscalationLevel() { return escalationLevel; }
    public void setEscalationLevel(Integer escalationLevel) {
        this.escalationLevel = escalationLevel;
    }

    public LocalDateTime getLastEscalatedAt() { return lastEscalatedAt; }
    public void setLastEscalatedAt(LocalDateTime lastEscalatedAt) {
        this.lastEscalatedAt = lastEscalatedAt;
    }
}
