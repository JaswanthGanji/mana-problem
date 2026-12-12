
package com.manaproblem.backend.vo;

public class WardVO {

    private Long id;
    private String wardNumber;
    private String wardName;
    private Long localBodyId;
    private String localBodyName;
    private Boolean active;

    public WardVO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getWardNumber() { return wardNumber; }
    public void setWardNumber(String wardNumber) { this.wardNumber = wardNumber; }

    public String getWardName() { return wardName; }
    public void setWardName(String wardName) { this.wardName = wardName; }

    public Long getLocalBodyId() { return localBodyId; }
    public void setLocalBodyId(Long localBodyId) { this.localBodyId = localBodyId; }

    public String getLocalBodyName() { return localBodyName; }
    public void setLocalBodyName(String localBodyName) { this.localBodyName = localBodyName; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
