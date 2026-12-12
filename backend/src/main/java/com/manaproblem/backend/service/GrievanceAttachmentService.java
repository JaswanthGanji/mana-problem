
package com.manaproblem.backend.service;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;

@Service
@Transactional
public class GrievanceAttachmentService {

    private final GrievanceAttachmentRepository attachmentRepository;
    private final GrievanceRepository grievanceRepository;
    private final UserRepository userRepository;

    @Value("${mana.upload.directory:uploads/grievances}")
    private String uploadDirectory;

    private static final long MAX_SIZE = 10 * 1024 * 1024;

    public GrievanceAttachmentService(
            GrievanceAttachmentRepository attachmentRepository,
            GrievanceRepository grievanceRepository,
            UserRepository userRepository) {
        this.attachmentRepository = attachmentRepository;
        this.grievanceRepository = grievanceRepository;
        this.userRepository = userRepository;
    }

    public GrievanceAttachmentBO upload(
            Integer grievanceId, MultipartFile file, String email) {

        UserBO user = getUser(email);
        GrievanceBO grievance = getGrievance(grievanceId);
        validateAccess(user, grievance);

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please select a file");
        }

        if (file.getSize() > MAX_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Maximum file size is 10 MB");
        }

        String originalName = file.getOriginalFilename();
        String extension = getExtension(originalName);

        if (!List.of("pdf", "jpg", "jpeg", "png").contains(extension)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only PDF, JPG and PNG files are allowed");
        }

        String contentType = file.getContentType();

        boolean validType =
                ("pdf".equals(extension) && "application/pdf".equals(contentType))
                || (("jpg".equals(extension) || "jpeg".equals(extension))
                    && "image/jpeg".equals(contentType))
                || ("png".equals(extension) && "image/png".equals(contentType));

        if (!validType) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "File type does not match its extension");
        }

        String storedName = UUID.randomUUID() + "." + extension;

        try {
            Path directory = Paths.get(uploadDirectory)
                    .toAbsolutePath().normalize();

            Files.createDirectories(directory);

            Path destination = directory.resolve(storedName).normalize();

            if (!destination.startsWith(directory)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid file path");
            }

            Files.copy(file.getInputStream(), destination);

            GrievanceAttachmentBO attachment =
                    new GrievanceAttachmentBO();

            attachment.setGrievance(grievance);
            attachment.setUploadedBy(user);
            attachment.setOriginalFileName(
                    Paths.get(originalName).getFileName().toString());
            attachment.setStoredFileName(storedName);
            attachment.setFileType(contentType);
            attachment.setFileSize(file.getSize());

            return attachmentRepository.save(attachment);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "File upload failed");
        }
    }

    @Transactional(readOnly = true)
    public List<GrievanceAttachmentBO> getAttachments(
            Integer grievanceId, String email) {

        UserBO user = getUser(email);
        GrievanceBO grievance = getGrievance(grievanceId);
        validateAccess(user, grievance);

        return attachmentRepository
                .findByGrievance_IdOrderByUploadedAtDesc(grievanceId);
    }

    @Transactional(readOnly = true)
    public Resource download(
            Integer grievanceId, Long attachmentId, String email) {

        UserBO user = getUser(email);
        GrievanceBO grievance = getGrievance(grievanceId);
        validateAccess(user, grievance);

        GrievanceAttachmentBO attachment =
                attachmentRepository.findByIdAndGrievance_Id(
                        attachmentId, grievanceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Attachment not found"));

        try {
            Path path = Paths.get(uploadDirectory)
                    .toAbsolutePath().normalize()
                    .resolve(attachment.getStoredFileName()).normalize();

            if (!path.startsWith(Paths.get(uploadDirectory)
                    .toAbsolutePath().normalize())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid file path");
            }

            Resource resource = new UrlResource(path.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "File not found");
            }

            return resource;

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Unable to read file");
        }
    }

    private UserBO getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private GrievanceBO getGrievance(Integer id) {
        return grievanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Grievance not found"));
    }

    private void validateAccess(UserBO user, GrievanceBO grievance) {
        boolean admin = "ADMIN".equalsIgnoreCase(user.getRole());
        boolean owner = grievance.getUser() != null
                && grievance.getUser().getId().equals(user.getId());

        if (!admin && !owner) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }
    }

    private String getExtension(String name) {
        if (name == null || !name.contains(".")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid file name");
        }
        return name.substring(name.lastIndexOf('.') + 1).toLowerCase();
    }
}
