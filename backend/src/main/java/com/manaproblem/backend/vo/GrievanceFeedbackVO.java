
package com.manaproblem.backend.vo;

import java.time.LocalDateTime;

public class GrievanceFeedbackVO {

    private Long id;
    private Integer grievanceDatabaseId;
    private String grievanceId;
    private String citizenName;
    private Integer rating;
    private String comments;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getGrievanceDatabaseId() { return grievanceDatabaseId; }
    public void setGrievanceDatabaseId(Integer grievanceDatabaseId) {
        this.grievanceDatabaseId = grievanceDatabaseId;
    }

    public String getGrievanceId() { return grievanceId; }
    public void setGrievanceId(String grievanceId) { this.grievanceId = grievanceId; }

    public String getCitizenName() { return citizenName; }
    public void setCitizenName(String citizenName) { this.citizenName = citizenName; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
