
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.*;

@Entity
@Table(
    name = "grievance_feedback",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_feedback_grievance",
            columnNames = "grievance_id"
        )
    }
)
public class GrievanceFeedbackBO {

    private Long id;
    private GrievanceBO grievance;
    private UserBO citizen;
    private Integer rating;
    private String comments;
    private LocalDateTime createdAt;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grievance_id", nullable = false)
    public GrievanceBO getGrievance() { return grievance; }
    public void setGrievance(GrievanceBO grievance) { this.grievance = grievance; }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citizen_id", nullable = false)
    public UserBO getCitizen() { return citizen; }
    public void setCitizen(UserBO citizen) { this.citizen = citizen; }

    @Column(nullable = false)
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    @Column(length = 1000)
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    @CreationTimestamp
    @Column(updatable = false)
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
