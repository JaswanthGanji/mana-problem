
package com.manaproblem.backend.vo;

import java.time.LocalDate;

public class EmployeeJurisdictionAssignmentVO {

    private Long employeeProfileId;
    private String jurisdictionType;

    private Long stateId;
    private Long districtId;
    private Long mandalId;
    private Long localBodyId;
    private Long villageId;
    private Long wardId;

    private String assignmentType;
    private LocalDate effectiveFrom;

    public Long getEmployeeProfileId() { return employeeProfileId; }
    public void setEmployeeProfileId(Long employeeProfileId) {
        this.employeeProfileId = employeeProfileId;
    }

    public String getJurisdictionType() { return jurisdictionType; }
    public void setJurisdictionType(String jurisdictionType) {
        this.jurisdictionType = jurisdictionType;
    }

    public Long getStateId() { return stateId; }
    public void setStateId(Long stateId) { this.stateId = stateId; }

    public Long getDistrictId() { return districtId; }
    public void setDistrictId(Long districtId) { this.districtId = districtId; }

    public Long getMandalId() { return mandalId; }
    public void setMandalId(Long mandalId) { this.mandalId = mandalId; }

    public Long getLocalBodyId() { return localBodyId; }
    public void setLocalBodyId(Long localBodyId) { this.localBodyId = localBodyId; }

    public Long getVillageId() { return villageId; }
    public void setVillageId(Long villageId) { this.villageId = villageId; }

    public Long getWardId() { return wardId; }
    public void setWardId(Long wardId) { this.wardId = wardId; }

    public String getAssignmentType() { return assignmentType; }
    public void setAssignmentType(String assignmentType) {
        this.assignmentType = assignmentType;
    }

    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(LocalDate effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }
}
