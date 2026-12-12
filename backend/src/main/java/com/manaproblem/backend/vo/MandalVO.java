
package com.manaproblem.backend.vo;

public class MandalVO {

    private Long id;
    private String mandalName;
    private String mandalCode;
    private Long districtId;
    private String districtName;
    private Boolean active;

    public MandalVO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMandalName() { return mandalName; }
    public void setMandalName(String mandalName) { this.mandalName = mandalName; }

    public String getMandalCode() { return mandalCode; }
    public void setMandalCode(String mandalCode) { this.mandalCode = mandalCode; }

    public Long getDistrictId() { return districtId; }
    public void setDistrictId(Long districtId) { this.districtId = districtId; }

    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
