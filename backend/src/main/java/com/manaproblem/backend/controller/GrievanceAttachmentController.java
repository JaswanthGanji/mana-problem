
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.bo.GrievanceAttachmentBO;
import com.manaproblem.backend.service.GrievanceAttachmentService;

@RestController
@RequestMapping("/api/grievances")
public class GrievanceAttachmentController {

    private final GrievanceAttachmentService attachmentService;

    public GrievanceAttachmentController(
            GrievanceAttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PostMapping(
        value = "/{grievanceId}/attachments",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public GrievanceAttachmentBO upload(
            @PathVariable Integer grievanceId,
            @RequestParam("file") MultipartFile file,
            Principal principal) {

        return attachmentService.upload(
                grievanceId, file, getEmail(principal));
    }

    @GetMapping("/{grievanceId}/attachments")
    public List<GrievanceAttachmentBO> getAttachments(
            @PathVariable Integer grievanceId,
            Principal principal) {

        return attachmentService.getAttachments(
                grievanceId, getEmail(principal));
    }

    @GetMapping("/{grievanceId}/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> download(
            @PathVariable Integer grievanceId,
            @PathVariable Long attachmentId,
            Principal principal) {

        Resource resource = attachmentService.download(
                grievanceId, attachmentId, getEmail(principal));

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    private String getEmail(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Login required");
        }
        return principal.getName();
    }
}
