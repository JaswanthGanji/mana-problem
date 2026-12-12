
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.ServiceRequestBO;

@Repository
public interface ServiceRequestRepository
        extends JpaRepository<ServiceRequestBO, Long> {

    List<ServiceRequestBO> findByCitizen_IdOrderByCreatedAtDesc(Long citizenId);

    Optional<ServiceRequestBO> findByRequestNumber(String requestNumber);

    Optional<ServiceRequestBO> findByIdAndCitizen_Id(Long id, Long citizenId);

    List<ServiceRequestBO> findByStatusOrderByCreatedAtDesc(String status);

    List<ServiceRequestBO> findAllByOrderByCreatedAtDesc();

    long countByStatus(String status);
}
