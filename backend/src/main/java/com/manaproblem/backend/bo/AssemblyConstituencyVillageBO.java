
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;

@Entity
@Table(
    name = "assembly_constituency_villages",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_acv_mapping",
            columnNames = {"constituency_id", "village_id"}
        )
    }
)
public class AssemblyConstituencyVillageBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "constituency_id", nullable = false)
    private ConstituencyBO constituency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "village_id", nullable = false)
    private VillageBO village;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public AssemblyConstituencyVillageBO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ConstituencyBO getConstituency() { return constituency; }
    public void setConstituency(ConstituencyBO constituency) { this.constituency = constituency; }

    public VillageBO getVillage() { return village; }
    public void setVillage(VillageBO village) { this.village = village; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
