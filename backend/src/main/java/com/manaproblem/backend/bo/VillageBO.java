
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;

@Entity
@Table(
    name = "villages",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_village_mandal",
            columnNames = {"village_name", "mandal_id"}
        ),
        @UniqueConstraint(
            name = "uk_village_code",
            columnNames = {"village_code"}
        )
    }
)
public class VillageBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "village_name", nullable = false, length = 150)
    private String villageName;

    @Column(name = "village_code", length = 30)
    private String villageCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id", nullable = false)
    private DistrictBO district;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mandal_id", nullable = false)
    private MandalBO mandal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "local_body_id")
    private LocalBodyBO localBody;

    @Column(nullable = false)
    private Boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public VillageBO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVillageName() { return villageName; }
    public void setVillageName(String villageName) { this.villageName = villageName; }

    public String getVillageCode() { return villageCode; }
    public void setVillageCode(String villageCode) { this.villageCode = villageCode; }

    public DistrictBO getDistrict() { return district; }
    public void setDistrict(DistrictBO district) { this.district = district; }

    public MandalBO getMandal() { return mandal; }
    public void setMandal(MandalBO mandal) { this.mandal = mandal; }

    public LocalBodyBO getLocalBody() { return localBody; }
    public void setLocalBody(LocalBodyBO localBody) { this.localBody = localBody; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
