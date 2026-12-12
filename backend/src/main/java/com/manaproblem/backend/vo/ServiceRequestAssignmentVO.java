
package com.manaproblem.backend.vo;

import java.time.LocalDateTime;

public class ServiceRequestAssignmentVO {

    private Long id;
    private Long serviceRequestId;
    private String requestNumber;
    private String serviceName;
    private String department;
    private String requestStatus;
    private Long employeeId;
    private String employeeName;
    private String status;
    private String remarks;
    private String assignedByName;
    private LocalDateTime assignedAt;
    private LocalDateTime updatedAt;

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

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getRequestStatus() { return requestStatus; }
    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getAssignedByName() { return assignedByName; }
    public void setAssignedByName(String assignedByName) {
        this.assignedByName = assignedByName;
    }

    public LocalDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
