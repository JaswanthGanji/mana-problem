
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.*;

@Entity
@Table(name = "grievance_messages")
public class GrievanceMessageBO {

    private Long id;
    private GrievanceBO grievance;
    private UserBO sender;
    private String message;
    private LocalDateTime createdAt;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grievance_id", nullable = false)
    public GrievanceBO getGrievance() { return grievance; }
    public void setGrievance(GrievanceBO grievance) { this.grievance = grievance; }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    public UserBO getSender() { return sender; }
    public void setSender(UserBO sender) { this.sender = sender; }

    @Column(nullable = false, length = 2000)
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    @CreationTimestamp
    @Column(updatable = false)
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
