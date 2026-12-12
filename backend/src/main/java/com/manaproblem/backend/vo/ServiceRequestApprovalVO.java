
package com.manaproblem.backend.vo;

import java.time.LocalDateTime;

public class ServiceRequestApprovalVO {

    private Long id;
    private Long requestId;
    private String requestNumber;
    private String serviceName;
    private String action;
    private String approvalLevel;
    private String remarks;
    private Long actionById;
    private String actionByName;
    private String actionByRole;
    private LocalDateTime actionAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }

    public String getRequestNumber() { return requestNumber; }
    public void setRequestNumber(String requestNumber) { this.requestNumber = requestNumber; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getApprovalLevel() { return approvalLevel; }
    public void setApprovalLevel(String approvalLevel) { this.approvalLevel = approvalLevel; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public Long getActionById() { return actionById; }
    public void setActionById(Long actionById) { this.actionById = actionById; }

    public String getActionByName() { return actionByName; }
    public void setActionByName(String actionByName) { this.actionByName = actionByName; }

    public String getActionByRole() { return actionByRole; }
    public void setActionByRole(String actionByRole) { this.actionByRole = actionByRole; }

    public LocalDateTime getActionAt() { return actionAt; }
    public void setActionAt(LocalDateTime actionAt) { this.actionAt = actionAt; }
}
