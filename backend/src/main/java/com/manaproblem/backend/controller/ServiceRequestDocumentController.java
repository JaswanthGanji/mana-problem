
package com.manaproblem.backend.controller;

import com.manaproblem.backend.service.ServiceRequestDocumentService;
import com.manaproblem.backend.vo.ServiceDocumentRequirementVO;
import com.manaproblem.backend.vo.ServiceRequestDocumentVO;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-request-documents")
@CrossOrigin(origins = "http://localhost:5173")
public class ServiceRequestDocumentController {

    private final ServiceRequestDocumentService documentService;

    public ServiceRequestDocumentController(
            ServiceRequestDocumentService documentService) {
        this.documentService = documentService;
    }

    // ADMIN: Create document requirement
    @PostMapping("/admin/requirements")
    public ServiceDocumentRequirementVO createRequirement(
            @RequestBody ServiceDocumentRequirementVO vo,
            Principal principal) {

        return documentService.createRequirement(
                vo, principal.getName());
    }

    // CITIZEN: View required documents for a service
    @GetMapping("/requirements")
    public List<ServiceDocumentRequirementVO> getRequirements(
            @RequestParam String serviceName,
            @RequestParam String departmentName) {

        return documentService.getRequirements(
                serviceName, departmentName);
    }

    // CITIZEN: Upload document
    @PostMapping(
            value = "/citizen/{requestId}/upload/{requirementId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ServiceRequestDocumentVO uploadDocument(
            @PathVariable Long requestId,
            @PathVariable Long requirementId,
            @RequestParam("file") MultipartFile file,
            Principal principal) {

        return documentService.uploadDocument(
                requestId, requirementId, file, principal.getName());
    }

    // CITIZEN: View own request documents
    @GetMapping("/citizen/{requestId}/my")
    public List<ServiceRequestDocumentVO> getMyDocuments(
            @PathVariable Long requestId,
            Principal principal) {

        return documentService.getMyDocuments(
                requestId, principal.getName());
    }

    // ADMIN: View pending documents
    @GetMapping("/admin/pending")
    public List<ServiceRequestDocumentVO> getPendingDocuments(
            Principal principal) {

        return documentService.getPendingDocuments(principal.getName());
    }

    // ADMIN: Approve or reject
    @PatchMapping("/admin/{documentId}/review")
    public ServiceRequestDocumentVO reviewDocument(
            @PathVariable Long documentId,
            @RequestBody Map<String, String> body,
            Principal principal) {

        return documentService.reviewDocument(
                documentId,
                body.get("status"),
                body.get("remarks"),
                principal.getName());
    }

    // ADMIN or owning CITIZEN: Download
    @GetMapping("/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long documentId,
            Principal principal) {

        Resource resource = documentService.downloadDocument(
                documentId, principal.getName());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(resource.getFilename(),
                                        StandardCharsets.UTF_8)
                                .build().toString())
                .body(resource);
    }
}
