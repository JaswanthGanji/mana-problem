
package com.manaproblem.backend.vo;

import java.time.LocalDateTime;

public class GrievanceSlaRuleVO {

    private Long id;
    private String category;
    private String priority;
    private Integer targetHours;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Integer getTargetHours() {
        return targetHours;
    }

    public void setTargetHours(Integer targetHours) {
        this.targetHours = targetHours;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }


public void setUpdatedAt(LocalDateTime updatedAt) {
    this.updatedAt = updatedAt;
}


public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
}

}
