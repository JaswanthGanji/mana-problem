
package com.manaproblem.backend.bo;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;

@Entity
@Table(name = "grievance_attachments")
public class GrievanceAttachmentBO {

    private Long id;
    private GrievanceBO grievance;
    private UserBO uploadedBy;
    private String originalFileName;
    private String storedFileName;
    private String fileType;
    private Long fileSize;
    private LocalDateTime uploadedAt;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grievance_id", nullable = false)
    public GrievanceBO getGrievance() {
        return grievance;
    }

    public void setGrievance(GrievanceBO grievance) {
        this.grievance = grievance;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by", nullable = false)
    public UserBO getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(UserBO uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    @Column(nullable = false)
    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String name) {
        this.originalFileName = name;
    }

    @Column(nullable = false, unique = true)
    public String getStoredFileName() {
        return storedFileName;
    }

    public void setStoredFileName(String name) {
        this.storedFileName = name;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String type) {
        this.fileType = type;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long size) {
        this.fileSize = size;
    }

    @CreationTimestamp
    @Column(updatable = false)
    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime time) {
        this.uploadedAt = time;
    }
}
