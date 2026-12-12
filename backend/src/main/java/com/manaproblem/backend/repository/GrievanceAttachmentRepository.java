
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.manaproblem.backend.bo.GrievanceAttachmentBO;

public interface GrievanceAttachmentRepository
        extends JpaRepository<GrievanceAttachmentBO, Long> {

    List<GrievanceAttachmentBO>
        findByGrievance_IdOrderByUploadedAtDesc(Integer grievanceId);

    Optional<GrievanceAttachmentBO> findByIdAndGrievance_Id(
            Long id, Integer grievanceId);
}
