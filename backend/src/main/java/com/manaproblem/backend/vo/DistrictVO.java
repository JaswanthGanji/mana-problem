
package com.manaproblem.backend.vo;

public class DistrictVO {

    private Long id;
    private String districtName;
    private String districtCode;
    private Long stateId;
    private String stateName;
    private Boolean active;

    public DistrictVO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }

    public String getDistrictCode() { return districtCode; }
    public void setDistrictCode(String districtCode) { this.districtCode = districtCode; }

    public Long getStateId() { return stateId; }
    public void setStateId(Long stateId) { this.stateId = stateId; }

    public String getStateName() { return stateName; }
    public void setStateName(String stateName) { this.stateName = stateName; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
