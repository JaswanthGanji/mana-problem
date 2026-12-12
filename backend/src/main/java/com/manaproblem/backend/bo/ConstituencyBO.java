
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;

@Entity
@Table(
    name = "constituencies",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_constituency_code",
            columnNames = {"constituency_code"}
        ),
        @UniqueConstraint(
            name = "uk_constituency_name_type",
            columnNames = {"constituency_name", "constituency_type", "state_id"}
        )
    }
)
public class ConstituencyBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "constituency_name", nullable = false, length = 150)
    private String constituencyName;

    @Column(name = "constituency_code", length = 30)
    private String constituencyCode;

    @Column(name = "constituency_type", nullable = false, length = 30)
    private String constituencyType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "state_id", nullable = false)
    private StateBO state;

    @Column(nullable = false)
    private Boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public ConstituencyBO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getConstituencyName() { return constituencyName; }
    public void setConstituencyName(String constituencyName) { this.constituencyName = constituencyName; }

    public String getConstituencyCode() { return constituencyCode; }
    public void setConstituencyCode(String constituencyCode) { this.constituencyCode = constituencyCode; }

    public String getConstituencyType() { return constituencyType; }
    public void setConstituencyType(String constituencyType) { this.constituencyType = constituencyType; }

    public StateBO getState() { return state; }
    public void setState(StateBO state) { this.state = state; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
