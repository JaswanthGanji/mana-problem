
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;

@Entity
@Table(
    name = "mandals",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_mandal_district",
            columnNames = {"mandal_name", "district_id"}
        ),
        @UniqueConstraint(
            name = "uk_mandal_code",
            columnNames = {"mandal_code", "district_id"}
        )
    }
)
public class MandalBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "mandal_name", nullable = false, length = 150)
    private String mandalName;

    @Column(name = "mandal_code", length = 30)
    private String mandalCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id", nullable = false)
    private DistrictBO district;

    @Column(nullable = false)
    private Boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public MandalBO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMandalName() { return mandalName; }
    public void setMandalName(String mandalName) { this.mandalName = mandalName; }

    public String getMandalCode() { return mandalCode; }
    public void setMandalCode(String mandalCode) { this.mandalCode = mandalCode; }

    public DistrictBO getDistrict() { return district; }
    public void setDistrict(DistrictBO district) { this.district = district; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
