
package com.manaproblem.backend.service;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;
import com.manaproblem.backend.vo.GovernmentOfficeDepartmentVO;

@Service
public class GovernmentOfficeDepartmentService {

    private final GovernmentOfficeDepartmentRepository mappingRepository;
    private final GovernmentOfficeRepository officeRepository;
    private final DepartmentRepository departmentRepository;

    public GovernmentOfficeDepartmentService(
            GovernmentOfficeDepartmentRepository mappingRepository,
            GovernmentOfficeRepository officeRepository,
            DepartmentRepository departmentRepository) {

        this.mappingRepository = mappingRepository;
        this.officeRepository = officeRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional
    public GovernmentOfficeDepartmentVO assignDepartment(
            GovernmentOfficeDepartmentVO vo) {

        if (vo.getOfficeId() == null || vo.getDepartmentId() == null) {
            throw new RuntimeException("Office ID and Department ID are required");
        }

        GovernmentOfficeBO office = officeRepository.findById(vo.getOfficeId())
                .orElseThrow(() -> new RuntimeException("Office not found"));

        if (!"ACTIVE".equalsIgnoreCase(office.getOfficeStatus())) {
            throw new RuntimeException("Cannot assign department to inactive office");
        }

        DepartmentBO department = departmentRepository.findById(vo.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        if (mappingRepository.existsByOffice_IdAndDepartment_Id(
                vo.getOfficeId(), vo.getDepartmentId())) {
            throw new RuntimeException("Department is already mapped to this office");
        }

        GovernmentOfficeDepartmentBO mapping =
                new GovernmentOfficeDepartmentBO();

        mapping.setOffice(office);
        mapping.setDepartment(department);
        mapping.setAssignmentStatus("ACTIVE");

        return convertToVO(mappingRepository.save(mapping));
    }

    public List<GovernmentOfficeDepartmentVO> getByOffice(Long officeId) {
        return mappingRepository.findByOffice_Id(officeId).stream()
                .map(this::convertToVO).collect(Collectors.toList());
    }

    public List<GovernmentOfficeDepartmentVO> getByDepartment(Long departmentId) {
        return mappingRepository.findByDepartment_Id(departmentId).stream()
                .map(this::convertToVO).collect(Collectors.toList());
    }

    @Transactional
    public GovernmentOfficeDepartmentVO updateStatus(Long id, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);

        if (!List.of("ACTIVE", "INACTIVE").contains(normalized)) {
            throw new RuntimeException("Invalid assignment status");
        }

        GovernmentOfficeDepartmentBO mapping = mappingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Office department mapping not found"));

        mapping.setAssignmentStatus(normalized);
        return convertToVO(mappingRepository.save(mapping));
    }

    private GovernmentOfficeDepartmentVO convertToVO(
            GovernmentOfficeDepartmentBO mapping) {

        GovernmentOfficeDepartmentVO vo = new GovernmentOfficeDepartmentVO();

        vo.setId(mapping.getId());
        vo.setOfficeId(mapping.getOffice().getId());
        vo.setOfficeName(mapping.getOffice().getOfficeName());
        vo.setDepartmentId(mapping.getDepartment().getId());
        vo.setDepartmentName(mapping.getDepartment().getDepartmentName());
        vo.setAssignmentStatus(mapping.getAssignmentStatus());
        vo.setCreatedAt(mapping.getCreatedAt());

        return vo;
    }
}
