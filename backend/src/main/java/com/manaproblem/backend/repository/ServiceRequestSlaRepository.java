
package com.manaproblem.backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.ServiceRequestSlaBO;

@Repository
public interface ServiceRequestSlaRepository
        extends JpaRepository<ServiceRequestSlaBO, Long> {

    Optional<ServiceRequestSlaBO> findByServiceRequest_Id(Long requestId);

    List<ServiceRequestSlaBO> findByStatusAndDueTimeBefore(
            String status, LocalDateTime time);

    List<ServiceRequestSlaBO> findByStatusOrderByDueTimeAsc(String status);

    long countByStatus(String status);
}
