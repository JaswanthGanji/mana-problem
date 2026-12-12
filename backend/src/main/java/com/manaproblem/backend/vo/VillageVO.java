
package com.manaproblem.backend.vo;

public class VillageVO {

    private Long id;
    private String villageName;
    private String villageCode;
    private Long districtId;
    private String districtName;
    private Long mandalId;
    private String mandalName;
    private Long localBodyId;
    private String localBodyName;
    private Boolean active;

    public VillageVO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVillageName() { return villageName; }
    public void setVillageName(String villageName) { this.villageName = villageName; }

    public String getVillageCode() { return villageCode; }
    public void setVillageCode(String villageCode) { this.villageCode = villageCode; }

    public Long getDistrictId() { return districtId; }
    public void setDistrictId(Long districtId) { this.districtId = districtId; }

    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }

    public Long getMandalId() { return mandalId; }
    public void setMandalId(Long mandalId) { this.mandalId = mandalId; }

    public String getMandalName() { return mandalName; }
    public void setMandalName(String mandalName) { this.mandalName = mandalName; }

    public Long getLocalBodyId() { return localBodyId; }
    public void setLocalBodyId(Long localBodyId) { this.localBodyId = localBodyId; }

    public String getLocalBodyName() { return localBodyName; }
    public void setLocalBodyName(String localBodyName) { this.localBodyName = localBodyName; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
