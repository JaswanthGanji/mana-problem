
package com.manaproblem.backend.service;

import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;
import com.manaproblem.backend.vo.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ServiceRequestDocumentService {

    private final ServiceDocumentRequirementRepository requirementRepository;
    private final ServiceRequestDocumentRepository documentRepository;
    private final ServiceRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    @Value("${mana.upload.service-request-dir:uploads/service-requests}")
    private String uploadDirectory;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    public ServiceRequestDocumentService(
            ServiceDocumentRequirementRepository requirementRepository,
            ServiceRequestDocumentRepository documentRepository,
            ServiceRequestRepository requestRepository,
            UserRepository userRepository,
            NotificationService notificationService,
            AuditLogService auditLogService) {

        this.requirementRepository = requirementRepository;
        this.documentRepository = documentRepository;
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    // ADMIN: Add a document requirement for a service
    @Transactional
    public ServiceDocumentRequirementVO createRequirement(
            ServiceDocumentRequirementVO vo, String email) {

        UserBO admin = getAdmin(email);

        if (vo.getServiceName() == null || vo.getServiceName().isBlank()
                || vo.getDepartmentName() == null || vo.getDepartmentName().isBlank()
                || vo.getDocumentName() == null || vo.getDocumentName().isBlank()) {
            throw new RuntimeException(
                    "Service name, department and document name are required");
        }

        if (requirementRepository
                .existsByServiceNameIgnoreCaseAndDepartmentNameIgnoreCaseAndDocumentNameIgnoreCase(
                        vo.getServiceName().trim(),
                        vo.getDepartmentName().trim(),
                        vo.getDocumentName().trim())) {
            throw new RuntimeException("Document requirement already exists");
        }

        ServiceDocumentRequirementBO requirement =
                new ServiceDocumentRequirementBO();

        requirement.setServiceName(vo.getServiceName().trim());
        requirement.setDepartmentName(vo.getDepartmentName().trim());
        requirement.setDocumentName(vo.getDocumentName().trim());
        requirement.setInstructions(vo.getInstructions());
        requirement.setMandatory(
                vo.getMandatory() == null ? true : vo.getMandatory());
        requirement.setActive(true);

        ServiceDocumentRequirementBO saved =
                requirementRepository.save(requirement);

        auditLogService.recordAction(
                admin.getId(), email, admin.getRole(),
                "SERVICE_DOCUMENT", "CREATE_REQUIREMENT",
                "Created document requirement: " + saved.getDocumentName(),
                String.valueOf(saved.getId()));

        return convertRequirement(saved);
    }

    // CITIZEN: View active requirements for a service
    public List<ServiceDocumentRequirementVO> getRequirements(
            String serviceName, String departmentName) {

        return requirementRepository
                .findByServiceNameAndDepartmentNameAndActiveTrue(
                        serviceName, departmentName)
                .stream()
                .map(this::convertRequirement)
                .toList();
    }

    // CITIZEN: Upload a document for own service request
    @Transactional
    public ServiceRequestDocumentVO uploadDocument(
            Long requestId, Long requirementId,
            MultipartFile file, String email) {

        UserBO citizen = getUser(email);

        if (!"CITIZEN".equalsIgnoreCase(citizen.getRole())) {
            throw new RuntimeException("Only citizens can upload documents");
        }

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a file");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("Maximum file size is 10 MB");
        }

        ServiceRequestBO request = requestRepository
                .findByIdAndCitizen_Id(requestId, citizen.getId())
                .orElseThrow(() -> new RuntimeException(
                        "Service request not found"));

        ServiceDocumentRequirementBO requirement =
                requirementRepository.findById(requirementId)
                        .orElseThrow(() -> new RuntimeException(
                                "Document requirement not found"));

        if (!Boolean.TRUE.equals(requirement.getActive())) {
            throw new RuntimeException("This document requirement is inactive");
        }

if (request.getServiceName() == null
        || request.getDepartment() == null
        || !request.getServiceName().equalsIgnoreCase(
                requirement.getServiceName())
        || !request.getDepartment().equalsIgnoreCase(
                requirement.getDepartmentName())) {
            throw new RuntimeException(
                    "Document requirement does not match this service request");
        }

        boolean alreadySubmitted = documentRepository
                .existsByServiceRequest_IdAndRequirement_IdAndStatusIn(
                        requestId, requirementId,
                        List.of("PENDING", "APPROVED"));

        if (alreadySubmitted) {
            throw new RuntimeException(
                    "This document is already submitted or approved");
        }

        String originalName = file.getOriginalFilename() == null
                ? "document" : Paths.get(file.getOriginalFilename())
                        .getFileName().toString();

        String extension = getExtension(originalName);
        validateFile(file, extension);

        String storedName = UUID.randomUUID() + "." + extension;

        Path root = Paths.get(uploadDirectory)
                .toAbsolutePath().normalize();

        Path destination = root.resolve(storedName).normalize();

        if (!destination.startsWith(root)) {
            throw new RuntimeException("Invalid file path");
        }

        try {
            Files.createDirectories(root);

            try (InputStream input = file.getInputStream()) {
                Files.copy(input, destination,
                        StandardCopyOption.REPLACE_EXISTING);
            }

            ServiceRequestDocumentBO document =
                    new ServiceRequestDocumentBO();

            document.setServiceRequest(request);
            document.setRequirement(requirement);
            document.setUploadedBy(citizen);
            document.setOriginalFileName(originalName);
            document.setStoredFileName(storedName);
            document.setFilePath(destination.toString());
            document.setContentType(file.getContentType());
            document.setFileSize(file.getSize());
            document.setStatus("PENDING");

            ServiceRequestDocumentBO saved =
                    documentRepository.save(document);

            notificationService.createNotification(
                    citizen.getId(),
                    "Document Uploaded",
                    "Your document " + requirement.getDocumentName()
                            + " was uploaded successfully.",
                    "SERVICE_DOCUMENT",
                    request.getId().intValue());

            auditLogService.recordAction(
                    citizen.getId(), email, citizen.getRole(),
                    "SERVICE_DOCUMENT", "UPLOAD",
                    "Uploaded document for request " + request.getRequestNumber(),
                    String.valueOf(saved.getId()));

            return convertDocument(saved);

        } catch (Exception e) {
            try {
                Files.deleteIfExists(destination);
            } catch (Exception ignored) {
            }

            if (e instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new RuntimeException("Document upload failed", e);
        }
    }

    // CITIZEN: View own uploaded documents
    public List<ServiceRequestDocumentVO> getMyDocuments(
            Long requestId, String email) {

        UserBO citizen = getUser(email);

        if (!"CITIZEN".equalsIgnoreCase(citizen.getRole())) {
            throw new RuntimeException("Only citizens can access this endpoint");
        }

        requestRepository.findByIdAndCitizen_Id(requestId, citizen.getId())
                .orElseThrow(() -> new RuntimeException(
                        "Service request not found"));

        return documentRepository
                .findByServiceRequest_IdOrderByUploadedAtDesc(requestId)
                .stream()
                .map(this::convertDocument)
                .toList();
    }

    // ADMIN: View documents waiting for review
    public List<ServiceRequestDocumentVO> getPendingDocuments(String email) {
        getAdmin(email);

        return documentRepository.findByStatusOrderByUploadedAtAsc("PENDING")
                .stream()
                .map(this::convertDocument)
                .toList();
    }

    // ADMIN: Approve or reject a document
    @Transactional
    public ServiceRequestDocumentVO reviewDocument(
            Long documentId, String status,
            String remarks, String email) {

        UserBO admin = getAdmin(email);

        if (status == null ||
                (!status.equals("APPROVED") && !status.equals("REJECTED"))) {
            throw new RuntimeException(
                    "Status must be APPROVED or REJECTED");
        }

        ServiceRequestDocumentBO document =
                documentRepository.findById(documentId)
                        .orElseThrow(() -> new RuntimeException(
                                "Document not found"));

        if (!"PENDING".equals(document.getStatus())) {
            throw new RuntimeException(
                    "Only pending documents can be reviewed");
        }

        if ("REJECTED".equals(status)
                && (remarks == null || remarks.isBlank())) {
            throw new RuntimeException(
                    "Remarks are required when rejecting a document");
        }

        document.setStatus(status);
        document.setRemarks(remarks);
        document.setReviewedBy(admin);
        document.setReviewedAt(LocalDateTime.now());

        ServiceRequestDocumentBO saved =
                documentRepository.save(document);

        Long citizenId = document.getServiceRequest()
                .getCitizen().getId();

        notificationService.createNotification(
                citizenId,
                "Document " + status,
                "Your document " + document.getRequirement().getDocumentName()
                        + " was " + status.toLowerCase()
                        + (remarks == null || remarks.isBlank()
                            ? "." : ". Remarks: " + remarks),
                "SERVICE_DOCUMENT",
                document.getServiceRequest().getId().intValue());

        auditLogService.recordAction(
                admin.getId(), email, admin.getRole(),
                "SERVICE_DOCUMENT", "REVIEW",
                "Document " + status + ". " + remarks,
                String.valueOf(documentId));

        return convertDocument(saved);
    }

    // ADMIN or owning CITIZEN: Download document
    public Resource downloadDocument(Long documentId, String email) {

        UserBO user = getUser(email);

        ServiceRequestDocumentBO document =
                documentRepository.findById(documentId)
                        .orElseThrow(() -> new RuntimeException(
                                "Document not found"));

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
        boolean isOwner = "CITIZEN".equalsIgnoreCase(user.getRole())
                && document.getServiceRequest().getCitizen().getId()
                        .equals(user.getId());

        if (!isAdmin && !isOwner) {
            throw new RuntimeException("Access denied");
        }

        try {
            Path root = Paths.get(uploadDirectory)
                    .toAbsolutePath().normalize();

            Path file = Paths.get(document.getFilePath())
                    .toAbsolutePath().normalize();

            if (!file.startsWith(root) || !Files.exists(file)) {
                throw new RuntimeException("File not found on server");
            }

            Resource resource = new FileSystemResource(file);

            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("File cannot be read");
            }

            return resource;

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Unable to access document", e);
        }
    }

    private void validateFile(MultipartFile file, String extension) {
        if (!List.of("pdf", "jpg", "jpeg", "png").contains(extension)) {
            throw new RuntimeException(
                    "Only PDF, JPG, JPEG and PNG files are allowed");
        }

        try (InputStream input = file.getInputStream()) {
            byte[] header = input.readNBytes(8);

            boolean valid = switch (extension) {
                case "pdf" -> header.length >= 5
                        && header[0] == '%'
                        && header[1] == 'P'
                        && header[2] == 'D'
                        && header[3] == 'F'
                        && header[4] == '-';

                case "jpg", "jpeg" -> header.length >= 3
                        && (header[0] & 0xFF) == 0xFF
                        && (header[1] & 0xFF) == 0xD8
                        && (header[2] & 0xFF) == 0xFF;

                case "png" -> header.length >= 8
                        && (header[0] & 0xFF) == 0x89
                        && header[1] == 'P'
                        && header[2] == 'N'
                        && header[3] == 'G'
                        && (header[4] & 0xFF) == 0x0D
                        && (header[5] & 0xFF) == 0x0A
                        && (header[6] & 0xFF) == 0x1A
                        && (header[7] & 0xFF) == 0x0A;

                default -> false;
            };

            if (!valid) {
                throw new RuntimeException(
                        "File content does not match its extension");
            }

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Unable to validate file", e);
        }
    }

    private String getExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            throw new RuntimeException("File extension is required");
        }
        return fileName.substring(dot + 1).toLowerCase();
    }

    private UserBO getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private UserBO getAdmin(String email) {
        UserBO user = getUser(email);

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException("Only Admin can perform this action");
        }

        return user;
    }

    private ServiceDocumentRequirementVO convertRequirement(
            ServiceDocumentRequirementBO entity) {

        ServiceDocumentRequirementVO vo =
                new ServiceDocumentRequirementVO();

        vo.setId(entity.getId());
        vo.setServiceName(entity.getServiceName());
        vo.setDepartmentName(entity.getDepartmentName());
        vo.setDocumentName(entity.getDocumentName());
        vo.setMandatory(entity.getMandatory());
        vo.setActive(entity.getActive());
        vo.setInstructions(entity.getInstructions());
        vo.setCreatedAt(entity.getCreatedAt());

        return vo;
    }

    private ServiceRequestDocumentVO convertDocument(
            ServiceRequestDocumentBO entity) {

        ServiceRequestDocumentVO vo = new ServiceRequestDocumentVO();

        vo.setId(entity.getId());
        vo.setRequestId(entity.getServiceRequest().getId());
        vo.setRequestNumber(entity.getServiceRequest().getRequestNumber());
        vo.setRequirementId(entity.getRequirement().getId());
        vo.setDocumentName(entity.getRequirement().getDocumentName());
        vo.setOriginalFileName(entity.getOriginalFileName());
        vo.setContentType(entity.getContentType());
        vo.setFileSize(entity.getFileSize());
        vo.setStatus(entity.getStatus());
        vo.setRemarks(entity.getRemarks());
        vo.setUploadedBy(entity.getUploadedBy().getFullName());
        vo.setReviewedBy(entity.getReviewedBy() == null
                ? null : entity.getReviewedBy().getFullName());
        vo.setUploadedAt(entity.getUploadedAt());
        vo.setReviewedAt(entity.getReviewedAt());

        return vo;
    }
}
