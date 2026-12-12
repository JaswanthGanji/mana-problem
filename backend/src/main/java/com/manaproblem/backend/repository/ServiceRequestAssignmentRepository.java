
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.ServiceRequestAssignmentBO;

@Repository
public interface ServiceRequestAssignmentRepository
        extends JpaRepository<ServiceRequestAssignmentBO, Long> {

    List<ServiceRequestAssignmentBO> findAllByOrderByAssignedAtDesc();

    Optional<ServiceRequestAssignmentBO>
    findByIdAndEmployee_Id(Long id, Long employeeId);

    List<ServiceRequestAssignmentBO>
    findByServiceRequest_IdAndStatusIn(
            Long requestId, List<String> statuses);



            long countByEmployee_Id(Long employeeId);

long countByEmployee_IdAndStatusIn(
        Long employeeId, List<String> statuses);

List<ServiceRequestAssignmentBO>
findByEmployee_IdAndStatusInOrderByAssignedAtDesc(
        Long employeeId, List<String> statuses);

List<ServiceRequestAssignmentBO>
findByEmployee_IdOrderByAssignedAtDesc(Long employeeId);
}

