
package com.manaproblem.backend.repository;

import com.manaproblem.backend.bo.ServiceDocumentRequirementBO;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceDocumentRequirementRepository
        extends JpaRepository<ServiceDocumentRequirementBO, Long> {

    List<ServiceDocumentRequirementBO>
    findByServiceNameAndDepartmentNameAndActiveTrue(
            String serviceName, String departmentName);

    boolean existsByServiceNameIgnoreCaseAndDepartmentNameIgnoreCaseAndDocumentNameIgnoreCase(
            String serviceName,
            String departmentName,
            String documentName);
}
