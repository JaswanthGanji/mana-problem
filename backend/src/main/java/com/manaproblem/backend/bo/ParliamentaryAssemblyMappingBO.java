
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;

@Entity
@Table(
    name = "parliamentary_assembly_mappings",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_pam_assembly",
            columnNames = {"assembly_constituency_id"}
        ),
        @UniqueConstraint(
            name = "uk_pam_mapping",
            columnNames = {
                "parliamentary_constituency_id",
                "assembly_constituency_id"
            }
        )
    }
)
public class ParliamentaryAssemblyMappingBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parliamentary_constituency_id", nullable = false)
    private ConstituencyBO parliamentaryConstituency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assembly_constituency_id", nullable = false)
    private ConstituencyBO assemblyConstituency;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public ParliamentaryAssemblyMappingBO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ConstituencyBO getParliamentaryConstituency() {
        return parliamentaryConstituency;
    }

    public void setParliamentaryConstituency(ConstituencyBO value) {
        this.parliamentaryConstituency = value;
    }

    public ConstituencyBO getAssemblyConstituency() {
        return assemblyConstituency;
    }

    public void setAssemblyConstituency(ConstituencyBO value) {
        this.assemblyConstituency = value;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
