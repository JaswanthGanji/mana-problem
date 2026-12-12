
package com.manaproblem.backend.repository;

import com.manaproblem.backend.bo.ServiceRequestDocumentBO;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceRequestDocumentRepository
        extends JpaRepository<ServiceRequestDocumentBO, Long> {

    List<ServiceRequestDocumentBO>
        findByServiceRequest_IdOrderByUploadedAtDesc(Long requestId);

    List<ServiceRequestDocumentBO>
        findByStatusOrderByUploadedAtAsc(String status);

    boolean existsByServiceRequest_IdAndRequirement_IdAndStatusIn(
            Long requestId, Long requirementId, List<String> statuses);
}
