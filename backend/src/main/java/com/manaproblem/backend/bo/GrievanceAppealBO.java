
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.*;

@Entity
@Table(name = "grievance_appeals")
public class GrievanceAppealBO {

    private Long id;
    private GrievanceBO grievance;
    private UserBO citizen;
    private UserBO reviewedBy;
    private String reason;
    private String status = "PENDING";
    private String adminRemarks;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grievance_id", nullable = false)
    public GrievanceBO getGrievance() { return grievance; }
    public void setGrievance(GrievanceBO grievance) { this.grievance = grievance; }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citizen_id", nullable = false)
    public UserBO getCitizen() { return citizen; }
    public void setCitizen(UserBO citizen) { this.citizen = citizen; }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    public UserBO getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(UserBO reviewedBy) { this.reviewedBy = reviewedBy; }

    @Column(nullable = false, length = 2000)
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    @Column(nullable = false, length = 30)
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Column(length = 1000)
    public String getAdminRemarks() { return adminRemarks; }
    public void setAdminRemarks(String adminRemarks) { this.adminRemarks = adminRemarks; }

    @CreationTimestamp
    @Column(updatable = false)
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
}
