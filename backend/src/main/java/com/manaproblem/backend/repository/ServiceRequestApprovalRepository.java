
package com.manaproblem.backend.repository;

import com.manaproblem.backend.bo.ServiceRequestApprovalBO;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceRequestApprovalRepository
        extends JpaRepository<ServiceRequestApprovalBO, Long> {

    List<ServiceRequestApprovalBO>
    findByServiceRequest_IdOrderByActionAtDesc(Long requestId);

    List<ServiceRequestApprovalBO>
    findAllByOrderByActionAtDesc();

    boolean existsByServiceRequest_IdAndApprovalLevelAndAction(
            Long requestId, String approvalLevel, String action);
}
