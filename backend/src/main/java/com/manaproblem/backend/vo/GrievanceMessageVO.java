
package com.manaproblem.backend.vo;

import java.time.LocalDateTime;

public class GrievanceMessageVO {

    private Long id;
    private Integer grievanceId;
    private String senderName;
    private String senderRole;
    private String message;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getGrievanceId() { return grievanceId; }
    public void setGrievanceId(Integer grievanceId) { this.grievanceId = grievanceId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSenderRole() { return senderRole; }
    public void setSenderRole(String senderRole) { this.senderRole = senderRole; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
