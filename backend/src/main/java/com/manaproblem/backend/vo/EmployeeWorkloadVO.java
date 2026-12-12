
package com.manaproblem.backend.vo;

public class EmployeeWorkloadVO {

    private Long employeeProfileId;
    private String employeeCode;
    private String designation;
    private String employmentStatus;
    private String availabilityStatus;
    private long activeAssignments;
    private long acceptedAssignments;
    private long totalWorkload;

    public Long getEmployeeProfileId() {
        return employeeProfileId;
    }

    public void setEmployeeProfileId(Long employeeProfileId) {
        this.employeeProfileId = employeeProfileId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getEmploymentStatus() {
        return employmentStatus;
    }

    public void setEmploymentStatus(String employmentStatus) {
        this.employmentStatus = employmentStatus;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public long getActiveAssignments() {
        return activeAssignments;
    }

    public void setActiveAssignments(long activeAssignments) {
        this.activeAssignments = activeAssignments;
    }

    public long getAcceptedAssignments() {
        return acceptedAssignments;
    }

    public void setAcceptedAssignments(long acceptedAssignments) {
        this.acceptedAssignments = acceptedAssignments;
    }

    public long getTotalWorkload() {
        return totalWorkload;
    }

    public void setTotalWorkload(long totalWorkload) {
        this.totalWorkload = totalWorkload;
    }
}
