
package com.manaproblem.backend.vo;

public class LocalBodyVO {

    private Long id;
    private String localBodyName;
    private String localBodyCode;
    private String localBodyType;
    private Long districtId;
    private String districtName;
    private Long mandalId;
    private String mandalName;
    private Boolean active;

    public LocalBodyVO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLocalBodyName() { return localBodyName; }
    public void setLocalBodyName(String localBodyName) { this.localBodyName = localBodyName; }

    public String getLocalBodyCode() { return localBodyCode; }
    public void setLocalBodyCode(String localBodyCode) { this.localBodyCode = localBodyCode; }

    public String getLocalBodyType() { return localBodyType; }
    public void setLocalBodyType(String localBodyType) { this.localBodyType = localBodyType; }

    public Long getDistrictId() { return districtId; }
    public void setDistrictId(Long districtId) { this.districtId = districtId; }

    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }

    public Long getMandalId() { return mandalId; }
    public void setMandalId(Long mandalId) { this.mandalId = mandalId; }

    public String getMandalName() { return mandalName; }
    public void setMandalName(String mandalName) { this.mandalName = mandalName; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
