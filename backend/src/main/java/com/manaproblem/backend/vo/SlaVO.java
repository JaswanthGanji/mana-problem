
package com.manaproblem.backend.vo;

public class SlaVO {

    private Long id;
    private Long departmentId;
    private Integer grievanceId;
    private String priority;
    private Integer resolutionHours;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

    public Integer getGrievanceId() { return grievanceId; }
    public void setGrievanceId(Integer grievanceId) { this.grievanceId = grievanceId; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public Integer getResolutionHours() { return resolutionHours; }
    public void setResolutionHours(Integer resolutionHours) { this.resolutionHours = resolutionHours; }
}
