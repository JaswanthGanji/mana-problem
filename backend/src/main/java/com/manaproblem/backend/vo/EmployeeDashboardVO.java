
package com.manaproblem.backend.vo;

public class EmployeeDashboardVO {

    private Long employeeId;
    private String employeeName;
    private long totalGrievances;
    private long pendingGrievances;
    private long totalServiceRequests;
    private long pendingServiceRequests;
    private long completedServiceRequests;
    private long overdueServiceRequests;
    private long pendingDocuments;
    private long pendingRecommendations;

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public long getTotalGrievances() { return totalGrievances; }
    public void setTotalGrievances(long totalGrievances) { this.totalGrievances = totalGrievances; }

    public long getPendingGrievances() { return pendingGrievances; }
    public void setPendingGrievances(long pendingGrievances) { this.pendingGrievances = pendingGrievances; }

    public long getTotalServiceRequests() { return totalServiceRequests; }
    public void setTotalServiceRequests(long totalServiceRequests) { this.totalServiceRequests = totalServiceRequests; }

    public long getPendingServiceRequests() { return pendingServiceRequests; }
    public void setPendingServiceRequests(long pendingServiceRequests) { this.pendingServiceRequests = pendingServiceRequests; }

    public long getCompletedServiceRequests() { return completedServiceRequests; }
    public void setCompletedServiceRequests(long completedServiceRequests) { this.completedServiceRequests = completedServiceRequests; }

    public long getOverdueServiceRequests() { return overdueServiceRequests; }
    public void setOverdueServiceRequests(long overdueServiceRequests) { this.overdueServiceRequests = overdueServiceRequests; }

    public long getPendingDocuments() { return pendingDocuments; }
    public void setPendingDocuments(long pendingDocuments) { this.pendingDocuments = pendingDocuments; }

    public long getPendingRecommendations() { return pendingRecommendations; }
    public void setPendingRecommendations(long pendingRecommendations) { this.pendingRecommendations = pendingRecommendations; }
}
