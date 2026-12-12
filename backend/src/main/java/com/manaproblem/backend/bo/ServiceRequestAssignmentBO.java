
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "service_request_assignments")
public class ServiceRequestAssignmentBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_request_id", nullable = false)
    private ServiceRequestBO serviceRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private UserBO employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by", nullable = false)
    private UserBO assignedBy;

    @Column(nullable = false)
    private String status = "ASSIGNED";

    @Column(length = 1000)
    private String remarks;

    private LocalDateTime assignedAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        assignedAt = LocalDateTime.now();
        updatedAt = assignedAt;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ServiceRequestBO getServiceRequest() { return serviceRequest; }
    public void setServiceRequest(ServiceRequestBO serviceRequest) {
        this.serviceRequest = serviceRequest;
    }

    public UserBO getEmployee() { return employee; }
    public void setEmployee(UserBO employee) { this.employee = employee; }

    public UserBO getAssignedBy() { return assignedBy; }
    public void setAssignedBy(UserBO assignedBy) { this.assignedBy = assignedBy; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(LocalDateTime assignedAt) { this.assignedAt = assignedAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
