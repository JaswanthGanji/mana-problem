
package com.manaproblem.backend.vo;

import java.util.List;

public class EmployeeHierarchyVO {

    private Long userId;
    private String employeeCode;
    private String designation;
    private String employmentStatus;

    private Long reportingManagerUserId;
    private String reportingManagerEmployeeCode;
    private String reportingManagerDesignation;

    private List<EmployeeHierarchyVO> teamMembers;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getEmploymentStatus() { return employmentStatus; }
    public void setEmploymentStatus(String employmentStatus) {
        this.employmentStatus = employmentStatus;
    }

    public Long getReportingManagerUserId() {
        return reportingManagerUserId;
    }

    public void setReportingManagerUserId(Long reportingManagerUserId) {
        this.reportingManagerUserId = reportingManagerUserId;
    }

    public String getReportingManagerEmployeeCode() {
        return reportingManagerEmployeeCode;
    }

    public void setReportingManagerEmployeeCode(
            String reportingManagerEmployeeCode) {
        this.reportingManagerEmployeeCode = reportingManagerEmployeeCode;
    }

    public String getReportingManagerDesignation() {
        return reportingManagerDesignation;
    }

    public void setReportingManagerDesignation(
            String reportingManagerDesignation) {
        this.reportingManagerDesignation = reportingManagerDesignation;
    }

    public List<EmployeeHierarchyVO> getTeamMembers() {
        return teamMembers;
    }

    public void setTeamMembers(List<EmployeeHierarchyVO> teamMembers) {
        this.teamMembers = teamMembers;
    }
}
