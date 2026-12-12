
package com.manaproblem.backend.bo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_request_documents")
public class ServiceRequestDocumentBO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_request_id", nullable = false)
    private ServiceRequestBO serviceRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requirement_id", nullable = false)
    private ServiceDocumentRequirementBO requirement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private UserBO uploadedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private UserBO reviewedBy;

    @Column(nullable = false)
    private String originalFileName;

    @Column(nullable = false, unique = true)
    private String storedFileName;

    @Column(nullable = false, length = 1000)
    private String filePath;

    private String contentType;
    private Long fileSize;

    @Column(nullable = false)
    private String status = "PENDING";

    @Column(length = 1000)
    private String remarks;

    private LocalDateTime uploadedAt;
    private LocalDateTime reviewedAt;

    @PrePersist
    public void onCreate() {
        uploadedAt = LocalDateTime.now();
        if (status == null) status = "PENDING";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ServiceRequestBO getServiceRequest() { return serviceRequest; }
    public void setServiceRequest(ServiceRequestBO serviceRequest) { this.serviceRequest = serviceRequest; }

    public ServiceDocumentRequirementBO getRequirement() { return requirement; }
    public void setRequirement(ServiceDocumentRequirementBO requirement) { this.requirement = requirement; }

    public UserBO getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(UserBO uploadedBy) { this.uploadedBy = uploadedBy; }

    public UserBO getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(UserBO reviewedBy) { this.reviewedBy = reviewedBy; }

    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }

    public String getStoredFileName() { return storedFileName; }
    public void setStoredFileName(String storedFileName) { this.storedFileName = storedFileName; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }

    public void setReviewedAt(LocalDateTime reviewedAt) {
    this.reviewedAt = reviewedAt;
}
}
