
package com.manaproblem.backend.vo;

import java.time.LocalDateTime;

public class GovernmentOfficeVO {

    private Long id;
    private String officeCode;
    private String officeName;
    private String officeLevel;
    private Long parentOfficeId;
    private Long stateId;
    private Long districtId;
    private Long mandalId;
    private Long localBodyId;
    private String officeAddress;
    private String contactNumber;
    private String officialEmail;
    private String officeStatus;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOfficeCode() { return officeCode; }
    public void setOfficeCode(String officeCode) { this.officeCode = officeCode; }

    public String getOfficeName() { return officeName; }
    public void setOfficeName(String officeName) { this.officeName = officeName; }

    public String getOfficeLevel() { return officeLevel; }
    public void setOfficeLevel(String officeLevel) { this.officeLevel = officeLevel; }

    public Long getParentOfficeId() { return parentOfficeId; }
    public void setParentOfficeId(Long parentOfficeId) { this.parentOfficeId = parentOfficeId; }

    public Long getStateId() { return stateId; }
    public void setStateId(Long stateId) { this.stateId = stateId; }

    public Long getDistrictId() { return districtId; }
    public void setDistrictId(Long districtId) { this.districtId = districtId; }

    public Long getMandalId() { return mandalId; }
    public void setMandalId(Long mandalId) { this.mandalId = mandalId; }

    public Long getLocalBodyId() { return localBodyId; }
    public void setLocalBodyId(Long localBodyId) { this.localBodyId = localBodyId; }

    public String getOfficeAddress() { return officeAddress; }
    public void setOfficeAddress(String officeAddress) { this.officeAddress = officeAddress; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getOfficialEmail() { return officialEmail; }
    public void setOfficialEmail(String officialEmail) { this.officialEmail = officialEmail; }

    public String getOfficeStatus() { return officeStatus; }
    public void setOfficeStatus(String officeStatus) { this.officeStatus = officeStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
