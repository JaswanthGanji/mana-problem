
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;

@Entity
@Table(
    name = "local_bodies",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_local_body_code",
            columnNames = {"local_body_code"}
        ),
        @UniqueConstraint(
            name = "uk_local_body_name_type",
            columnNames = {"local_body_name", "district_id", "local_body_type"}
        )
    }
)
public class LocalBodyBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "local_body_name", nullable = false, length = 150)
    private String localBodyName;

    @Column(name = "local_body_code", length = 30)
    private String localBodyCode;

    @Column(name = "local_body_type", nullable = false, length = 50)
    private String localBodyType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id", nullable = false)
    private DistrictBO district;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mandal_id")
    private MandalBO mandal;

    @Column(nullable = false)
    private Boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public LocalBodyBO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLocalBodyName() { return localBodyName; }
    public void setLocalBodyName(String localBodyName) { this.localBodyName = localBodyName; }

    public String getLocalBodyCode() { return localBodyCode; }
    public void setLocalBodyCode(String localBodyCode) { this.localBodyCode = localBodyCode; }

    public String getLocalBodyType() { return localBodyType; }
    public void setLocalBodyType(String localBodyType) { this.localBodyType = localBodyType; }

    public DistrictBO getDistrict() { return district; }
    public void setDistrict(DistrictBO district) { this.district = district; }

    public MandalBO getMandal() { return mandal; }
    public void setMandal(MandalBO mandal) { this.mandal = mandal; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
