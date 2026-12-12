
package com.manaproblem.backend.bo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_request_approvals")
public class ServiceRequestApprovalBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_request_id", nullable = false)
    private ServiceRequestBO serviceRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_by", nullable = false)
    private UserBO actionBy;

    @Column(nullable = false)
    private String action;

    @Column(length = 2000)
    private String remarks;

    private String approvalLevel;

    private LocalDateTime actionAt;

    @PrePersist
    public void onCreate() {
        actionAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ServiceRequestBO getServiceRequest() { return serviceRequest; }
    public void setServiceRequest(ServiceRequestBO serviceRequest) { this.serviceRequest = serviceRequest; }

    public UserBO getActionBy() { return actionBy; }
    public void setActionBy(UserBO actionBy) { this.actionBy = actionBy; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getApprovalLevel() { return approvalLevel; }
    public void setApprovalLevel(String approvalLevel) { this.approvalLevel = approvalLevel; }

    public LocalDateTime getActionAt() { return actionAt; }
}
