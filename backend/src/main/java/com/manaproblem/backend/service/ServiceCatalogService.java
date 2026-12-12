
package com.manaproblem.backend.service;

import com.manaproblem.backend.bo.ServiceCatalogBO;
import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.ServiceCatalogRepository;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.vo.ServiceCatalogVO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceCatalogService {

    private final ServiceCatalogRepository catalogRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public ServiceCatalogService(
            ServiceCatalogRepository catalogRepository,
            UserRepository userRepository,
            AuditLogService auditLogService) {

        this.catalogRepository = catalogRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public ServiceCatalogVO createService(ServiceCatalogVO vo, String email) {

        UserBO admin = getAdmin(email);

        validate(vo);

        if (catalogRepository
                .existsByServiceNameIgnoreCaseAndDepartmentNameIgnoreCase(
                        vo.getServiceName().trim(),
                        vo.getDepartmentName().trim())) {
            throw new RuntimeException("Service already exists in this department");
        }

        ServiceCatalogBO service = new ServiceCatalogBO();
        copyToEntity(vo, service);

        ServiceCatalogBO saved = catalogRepository.save(service);

        auditLogService.recordAction(
                admin.getId(), email, admin.getRole(),
                "SERVICE_CATALOG", "CREATE",
                "Created service: " + saved.getServiceName(),
                String.valueOf(saved.getId())
        );

        return convertToVO(saved);
    }

    public List<ServiceCatalogVO> getActiveServices() {
        return catalogRepository.findByActiveTrueOrderByCategoryAsc()
                .stream().map(this::convertToVO).toList();
    }

    public List<ServiceCatalogVO> getAllServices(String email) {
        getAdmin(email);
        return catalogRepository.findAll()
                .stream().map(this::convertToVO).toList();
    }

    public List<ServiceCatalogVO> getByCategory(String category) {
        return catalogRepository.findByCategoryAndActiveTrue(category)
                .stream().map(this::convertToVO).toList();
    }

    public List<ServiceCatalogVO> getByDepartment(String department) {
        return catalogRepository.findByDepartmentNameAndActiveTrue(department)
                .stream().map(this::convertToVO).toList();
    }

    @Transactional
    public ServiceCatalogVO updateService(
            Long id, ServiceCatalogVO vo, String email) {

        UserBO admin = getAdmin(email);
        validate(vo);

        ServiceCatalogBO service = catalogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found"));

        boolean duplicate = catalogRepository
                .existsByServiceNameIgnoreCaseAndDepartmentNameIgnoreCase(
                        vo.getServiceName().trim(),
                        vo.getDepartmentName().trim());

        if (duplicate &&
                (!service.getServiceName().equalsIgnoreCase(vo.getServiceName().trim())
                || !service.getDepartmentName().equalsIgnoreCase(
                        vo.getDepartmentName().trim()))) {
            throw new RuntimeException("Service already exists in this department");
        }

        copyToEntity(vo, service);
        ServiceCatalogBO updated = catalogRepository.save(service);

        auditLogService.recordAction(
                admin.getId(), email, admin.getRole(),
                "SERVICE_CATALOG", "UPDATE",
                "Updated service: " + updated.getServiceName(),
                String.valueOf(id)
        );

        return convertToVO(updated);
    }

    @Transactional
    public ServiceCatalogVO updateActiveStatus(
            Long id, Boolean active, String email) {

        UserBO admin = getAdmin(email);

        if (active == null) {
            throw new RuntimeException("Active status is required");
        }

        ServiceCatalogBO service = catalogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found"));

        service.setActive(active);
        ServiceCatalogBO updated = catalogRepository.save(service);

        auditLogService.recordAction(
                admin.getId(), email, admin.getRole(),
                "SERVICE_CATALOG", "UPDATE_STATUS",
                "Service active status changed to " + active,
                String.valueOf(id)
        );

        return convertToVO(updated);
    }

    private UserBO getAdmin(String email) {
        UserBO user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException("Only Admin can perform this action");
        }
        return user;
    }

    private void validate(ServiceCatalogVO vo) {
        if (vo == null ||
                vo.getServiceName() == null || vo.getServiceName().isBlank() ||
                vo.getCategory() == null || vo.getCategory().isBlank() ||
                vo.getDepartmentName() == null || vo.getDepartmentName().isBlank()) {
            throw new RuntimeException(
                    "Service name, category and department are required");
        }

        if (vo.getServiceFee() != null && vo.getServiceFee() < 0) {
            throw new RuntimeException("Service fee cannot be negative");
        }
    }

    private void copyToEntity(ServiceCatalogVO vo, ServiceCatalogBO service) {
        service.setServiceName(vo.getServiceName().trim());
        service.setCategory(vo.getCategory().trim());
        service.setDepartmentName(vo.getDepartmentName().trim());
        service.setDescription(vo.getDescription());
        service.setRequiredDocuments(vo.getRequiredDocuments());
        service.setEligibility(vo.getEligibility());
        service.setProcessingTime(vo.getProcessingTime());
        service.setServiceFee(vo.getServiceFee());

        if (vo.getActive() != null) {
            service.setActive(vo.getActive());
        }
    }

    private ServiceCatalogVO convertToVO(ServiceCatalogBO service) {
        ServiceCatalogVO vo = new ServiceCatalogVO();

        vo.setId(service.getId());
        vo.setServiceName(service.getServiceName());
        vo.setCategory(service.getCategory());
        vo.setDepartmentName(service.getDepartmentName());
        vo.setDescription(service.getDescription());
        vo.setRequiredDocuments(service.getRequiredDocuments());
        vo.setEligibility(service.getEligibility());
        vo.setProcessingTime(service.getProcessingTime());
        vo.setServiceFee(service.getServiceFee());
        vo.setActive(service.getActive());
        vo.setCreatedAt(service.getCreatedAt());
        vo.setUpdatedAt(service.getUpdatedAt());

        return vo;
    }
}
