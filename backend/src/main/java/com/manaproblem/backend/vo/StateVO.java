
package com.manaproblem.backend.vo;

public class StateVO {

    private Long id;
    private String stateName;
    private String stateCode;
    private String countryName;
    private Boolean active;

    public StateVO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStateName() { return stateName; }
    public void setStateName(String stateName) { this.stateName = stateName; }

    public String getStateCode() { return stateCode; }
    public void setStateCode(String stateCode) { this.stateCode = stateCode; }

    public String getCountryName() { return countryName; }
    public void setCountryName(String countryName) { this.countryName = countryName; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
