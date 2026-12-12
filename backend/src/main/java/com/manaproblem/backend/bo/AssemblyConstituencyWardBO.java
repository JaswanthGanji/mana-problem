
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;

@Entity
@Table(
    name = "assembly_constituency_wards",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_acw_mapping",
            columnNames = {"constituency_id", "ward_id"}
        )
    }
)
public class AssemblyConstituencyWardBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "constituency_id", nullable = false)
    private ConstituencyBO constituency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ward_id", nullable = false)
    private WardBO ward;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public AssemblyConstituencyWardBO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ConstituencyBO getConstituency() { return constituency; }
    public void setConstituency(ConstituencyBO constituency) { this.constituency = constituency; }

    public WardBO getWard() { return ward; }
    public void setWard(WardBO ward) { this.ward = ward; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
