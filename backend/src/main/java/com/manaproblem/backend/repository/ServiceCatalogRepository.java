
package com.manaproblem.backend.repository;

import com.manaproblem.backend.bo.ServiceCatalogBO;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceCatalogRepository
        extends JpaRepository<ServiceCatalogBO, Long> {

    List<ServiceCatalogBO> findByActiveTrueOrderByCategoryAsc();

    List<ServiceCatalogBO> findByCategoryAndActiveTrue(String category);

    List<ServiceCatalogBO> findByDepartmentNameAndActiveTrue(String departmentName);

    List<ServiceCatalogBO> findByDepartmentName(String departmentName);

    boolean existsByServiceNameIgnoreCaseAndDepartmentNameIgnoreCase(
            String serviceName, String departmentName);
}
