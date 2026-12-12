
package com.manaproblem.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.EmployeeAvailabilityBO;
import com.manaproblem.backend.bo.EmployeeProfileBO;
import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.EmployeeAvailabilityRepository;
import com.manaproblem.backend.repository.EmployeeProfileRepository;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.vo.EmployeeAvailabilityVO;

@Service
public class EmployeeAvailabilityService {

    private final EmployeeAvailabilityRepository availabilityRepository;
    private final EmployeeProfileRepository employeeRepository;
    private final UserRepository userRepository;

    private static final Set<String> VALID_STATUSES = Set.of(
        "AVAILABLE",
        "ON_LEAVE",
        "UNAVAILABLE",
        "SUSPENDED"
    );

    public EmployeeAvailabilityService(
            EmployeeAvailabilityRepository availabilityRepository,
            EmployeeProfileRepository employeeRepository,
            UserRepository userRepository) {

        this.availabilityRepository = availabilityRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public EmployeeAvailabilityVO updateAvailability(
            EmployeeAvailabilityVO vo,
            String adminEmail) {

        if (vo.getEmployeeProfileId() == null) {
            throw new RuntimeException("Employee ID is required");
        }

        if (vo.getAvailabilityStatus() == null
                || vo.getAvailabilityStatus().isBlank()) {
            throw new RuntimeException("Availability status is required");
        }

        String status = vo.getAvailabilityStatus()
                .trim().toUpperCase();

        if (!VALID_STATUSES.contains(status)) {
            throw new RuntimeException("Invalid availability status");
        }

        EmployeeProfileBO employee = employeeRepository
                .findById(vo.getEmployeeProfileId())
                .orElseThrow(() ->
                    new RuntimeException("Employee not found"));

        UserBO admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() ->
                    new RuntimeException("Admin user not found"));

        LocalDateTime now = LocalDateTime.now();

        // Close the previous open availability record.
        availabilityRepository
            .findTopByEmployeeProfile_IdAndEffectiveToIsNullOrderByEffectiveFromDesc(
                employee.getId()
            )
            .ifPresent(previous -> {

                if (previous.getEffectiveFrom().isAfter(now)) {
                    throw new RuntimeException(
                        "A future availability record already exists"
                    );
                }

                previous.setEffectiveTo(now);
                availabilityRepository.save(previous);
            });

        EmployeeAvailabilityBO availability =
                new EmployeeAvailabilityBO();

        availability.setEmployeeProfile(employee);
        availability.setAvailabilityStatus(status);
        availability.setEffectiveFrom(now);
        availability.setReason(vo.getReason());
        availability.setRemarks(vo.getRemarks());
        availability.setRecordedBy(admin);

        EmployeeAvailabilityBO saved =
                availabilityRepository.save(availability);

        return convertToVO(saved);
    }

    public List<EmployeeAvailabilityVO> getAllAvailability() {

        return availabilityRepository.findAllByOrderByEffectiveFromDesc()
                .stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    public List<EmployeeAvailabilityVO> getEmployeeHistory(
            Long employeeProfileId) {

        if (!employeeRepository.existsById(employeeProfileId)) {
            throw new RuntimeException("Employee not found");
        }

        return availabilityRepository
                .findByEmployeeProfile_IdOrderByEffectiveFromDesc(
                    employeeProfileId
                )
                .stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    public List<EmployeeAvailabilityVO> getByStatus(String status) {

        if (status == null || !VALID_STATUSES.contains(
                status.trim().toUpperCase())) {
            throw new RuntimeException("Invalid availability status");
        }

        return availabilityRepository
                .findByAvailabilityStatusOrderByEffectiveFromDesc(
                    status.trim().toUpperCase()
                )
                .stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private EmployeeAvailabilityVO convertToVO(
            EmployeeAvailabilityBO entity) {

        EmployeeAvailabilityVO vo = new EmployeeAvailabilityVO();

        vo.setId(entity.getId());
        vo.setEmployeeProfileId(
            entity.getEmployeeProfile().getId()
        );
        vo.setAvailabilityStatus(entity.getAvailabilityStatus());
        vo.setEffectiveFrom(entity.getEffectiveFrom());
        vo.setEffectiveTo(entity.getEffectiveTo());
        vo.setReason(entity.getReason());
        vo.setRemarks(entity.getRemarks());
        vo.setRecordedByUserId(entity.getRecordedBy().getId());
        vo.setCreatedAt(entity.getCreatedAt());

        return vo;
    }
}
