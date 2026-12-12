
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;

@Entity
@Table(
    name = "wards",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_ward_number_local_body",
            columnNames = {"ward_number", "local_body_id"}
        )
    }
)
public class WardBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ward_number", nullable = false, length = 30)
    private String wardNumber;

    @Column(name = "ward_name", length = 150)
    private String wardName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "local_body_id", nullable = false)
    private LocalBodyBO localBody;

    @Column(nullable = false)
    private Boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public WardBO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getWardNumber() { return wardNumber; }
    public void setWardNumber(String wardNumber) { this.wardNumber = wardNumber; }

    public String getWardName() { return wardName; }
    public void setWardName(String wardName) { this.wardName = wardName; }

    public LocalBodyBO getLocalBody() { return localBody; }
    public void setLocalBody(LocalBodyBO localBody) { this.localBody = localBody; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
