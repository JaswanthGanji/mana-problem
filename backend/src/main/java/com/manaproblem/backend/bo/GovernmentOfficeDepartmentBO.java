
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "government_office_departments",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_office_department",
            columnNames = {"office_id", "department_id"}
        )
    }
)
public class GovernmentOfficeDepartmentBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "office_id", nullable = false)
    private GovernmentOfficeBO office;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private DepartmentBO department;

    @Column(name = "assignment_status", nullable = false)
    private String assignmentStatus = "ACTIVE";

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public GovernmentOfficeBO getOffice() { return office; }
    public void setOffice(GovernmentOfficeBO office) { this.office = office; }

    public DepartmentBO getDepartment() { return department; }
    public void setDepartment(DepartmentBO department) { this.department = department; }

    public String getAssignmentStatus() { return assignmentStatus; }
    public void setAssignmentStatus(String assignmentStatus) { this.assignmentStatus = assignmentStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
