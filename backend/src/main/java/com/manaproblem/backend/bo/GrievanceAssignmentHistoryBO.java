
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "grievance_assignment_history")
public class GrievanceAssignmentHistoryBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assignment_id", nullable = false)
    private Long assignmentId;

    @Column(name = "action_type", nullable = false, length = 40)
    private String actionType;

    @Column(name = "previous_employee_profile_id")
    private Long previousEmployeeProfileId;

    @Column(name = "new_employee_profile_id")
    private Long newEmployeeProfileId;

    @Column(name = "action_by_user_id", nullable = false)
    private Long actionByUserId;

    @Column(name = "action_reason", columnDefinition = "TEXT")
    private String actionReason;

    @Column(name = "action_at", insertable = false, updatable = false)
    private LocalDateTime actionAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public Long getPreviousEmployeeProfileId() {
        return previousEmployeeProfileId;
    }

    public void setPreviousEmployeeProfileId(Long previousEmployeeProfileId) {
        this.previousEmployeeProfileId = previousEmployeeProfileId;
    }

    public Long getNewEmployeeProfileId() {
        return newEmployeeProfileId;
    }

    public void setNewEmployeeProfileId(Long newEmployeeProfileId) {
        this.newEmployeeProfileId = newEmployeeProfileId;
    }

    public Long getActionByUserId() {
        return actionByUserId;
    }

    public void setActionByUserId(Long actionByUserId) {
        this.actionByUserId = actionByUserId;
    }

    public String getActionReason() {
        return actionReason;
    }

    public void setActionReason(String actionReason) {
        this.actionReason = actionReason;
    }

    public LocalDateTime getActionAt() {
        return actionAt;
    }
}
