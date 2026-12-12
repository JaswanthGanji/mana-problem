
package com.manaproblem.backend.vo;

public class ConstituencyVO {

    private Long id;
    private String constituencyName;
    private String constituencyCode;
    private String constituencyType;
    private Long stateId;
    private String stateName;
    private Boolean active;

    public ConstituencyVO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getConstituencyName() { return constituencyName; }
    public void setConstituencyName(String constituencyName) { this.constituencyName = constituencyName; }

    public String getConstituencyCode() { return constituencyCode; }
    public void setConstituencyCode(String constituencyCode) { this.constituencyCode = constituencyCode; }

    public String getConstituencyType() { return constituencyType; }
    public void setConstituencyType(String constituencyType) { this.constituencyType = constituencyType; }

    public Long getStateId() { return stateId; }
    public void setStateId(Long stateId) { this.stateId = stateId; }

    public String getStateName() { return stateName; }
    public void setStateName(String stateName) { this.stateName = stateName; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
