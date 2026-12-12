
package com.manaproblem.backend.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;
import com.manaproblem.backend.vo.GrievanceAssignmentVO;

@Service
public class GrievanceAssignmentService {

    private final GrievanceAssignmentRepository assignmentRepository;
    private final GrievanceAssignmentHistoryRepository historyRepository;
    private final GrievanceRepository grievanceRepository;
    private final EmployeeProfileRepository employeeProfileRepository;
    private final EmployeeAvailabilityRepository availabilityRepository;
    private final UserRepository userRepository;

    private final DepartmentRepository departmentRepository;
    private final EmployeeDepartmentAssignmentRepository departmentAssignmentRepository;
    private final EmployeeJurisdictionAssignmentRepository jurisdictionAssignmentRepository;

    private final StateRepository stateRepository;
    private final DistrictRepository districtRepository;
    private final MandalRepository mandalRepository;
    private final VillageRepository villageRepository;

    private final NotificationService notificationService;

    private static final List<String> ACTIVE_STATUSES =
            List.of("ACTIVE", "ACCEPTED");

    public GrievanceAssignmentService(
            GrievanceAssignmentRepository assignmentRepository,
            GrievanceAssignmentHistoryRepository historyRepository,
            GrievanceRepository grievanceRepository,
            EmployeeProfileRepository employeeProfileRepository,
            EmployeeAvailabilityRepository availabilityRepository,
            UserRepository userRepository,
            DepartmentRepository departmentRepository,
            EmployeeDepartmentAssignmentRepository departmentAssignmentRepository,
            EmployeeJurisdictionAssignmentRepository jurisdictionAssignmentRepository,
            StateRepository stateRepository,
            DistrictRepository districtRepository,
            MandalRepository mandalRepository,
            VillageRepository villageRepository,
         NotificationService notificationService) {

        this.assignmentRepository = assignmentRepository;
        this.historyRepository = historyRepository;
        this.grievanceRepository = grievanceRepository;
        this.employeeProfileRepository = employeeProfileRepository;
        this.availabilityRepository = availabilityRepository;
        this.userRepository = userRepository;

        this.departmentRepository = departmentRepository;
        this.departmentAssignmentRepository = departmentAssignmentRepository;
        this.jurisdictionAssignmentRepository = jurisdictionAssignmentRepository;

        this.stateRepository = stateRepository;
        this.districtRepository = districtRepository;
        this.mandalRepository = mandalRepository;
        this.villageRepository = villageRepository;
        this.notificationService = notificationService;

    }

    // MANUAL ASSIGNMENT

    @Transactional
    public GrievanceAssignmentVO assignGrievance(
            GrievanceAssignmentVO vo,
            String adminEmail) {

        if (vo.getGrievanceId() == null ||
                vo.getEmployeeProfileId() == null) {
            throw new RuntimeException(
                    "Grievance ID and Employee ID are required");
        }

        lockGrievance(vo.getGrievanceId());

        if (hasActiveAssignment(vo.getGrievanceId())) {
            throw new RuntimeException(
                    "Grievance already has an active assignment");
        }

        UserBO admin = getUser(adminEmail);

        validateEmployee(vo.getEmployeeProfileId());

        GrievanceAssignmentBO assignment =
                new GrievanceAssignmentBO();

        assignment.setGrievanceId(vo.getGrievanceId());
        assignment.setEmployeeProfileId(vo.getEmployeeProfileId());
        assignment.setAssignedByUserId(admin.getId());
        assignment.setAssignmentType("MANUAL");
        assignment.setAssignmentStatus("ACTIVE");
        assignment.setAssignedAt(LocalDateTime.now());
        assignment.setAssignmentRemarks(vo.getAssignmentRemarks());

        GrievanceAssignmentBO saved =
                assignmentRepository.save(assignment);

        saveHistory(
                saved.getId(),
                "ASSIGNED",
                null,
                saved.getEmployeeProfileId(),
                admin.getId(),
                "Initial manual grievance assignment"
        );

        EmployeeProfileBO assignedEmployee =
        employeeProfileRepository.findById(saved.getEmployeeProfileId())
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));

notificationService.createNotification(
        assignedEmployee.getUserId(),
        "New Grievance Assigned",
        "A new grievance has been assigned to you. Grievance ID: "
                + saved.getGrievanceId(),
        "ASSIGNMENT",
        saved.getGrievanceId()
);

        return convertToVO(saved);
    }

    // AUTOMATIC DEPARTMENT + JURISDICTION + AVAILABILITY + WORKLOAD ASSIGNMENT

    @Transactional
    public GrievanceAssignmentVO autoAssignGrievance(
            Integer grievanceId,
            String adminEmail) {

        if (grievanceId == null) {
            throw new RuntimeException("Grievance ID is required");
        }

        GrievanceBO grievance = lockGrievance(grievanceId);

        if (hasActiveAssignment(grievanceId)) {
            throw new RuntimeException(
                    "Grievance already has an active assignment");
        }

        UserBO admin = getUser(adminEmail);

        // Resolve department

        if (grievance.getDepartment() == null ||
                grievance.getDepartment().isBlank()) {
            throw new RuntimeException(
                    "Grievance department is missing");
        }

        DepartmentBO department =
                departmentRepository
                        .findByDepartmentNameIgnoreCaseAndActiveTrue(
                                grievance.getDepartment().trim())
                        .orElseThrow(() -> new RuntimeException(
                                "Department not found: "
                                        + grievance.getDepartment()));

        // Resolve grievance geography

        GrievanceLocation location =
                resolveGrievanceLocation(grievance);

        // Get active employees

        List<EmployeeProfileBO> employees =
                employeeProfileRepository
                        .findByEmploymentStatusOrderByIdDesc("ACTIVE");

        
        EmployeeProfileBO selectedEmployee = null;
        long minimumWorkload = Long.MAX_VALUE;
        LocalDateTime selectedLastAssignedAt = null;

        LocalDate today = LocalDate.now();

        for (EmployeeProfileBO employee : employees) {

            Long employeeId = employee.getId();


            if (!isEmployeeAvailable(employeeId)) {
                continue;
            }


            boolean departmentMatched =
                    departmentAssignmentRepository
                            .findByEmployeeProfileIdAndAssignmentStatus(
                                    employeeId, "ACTIVE")
                            .stream()
                            .anyMatch(a ->
                                    department.getId().equals(a.getDepartmentId())
                                    && isEffectiveToday(
                                            a.getEffectiveFrom(),
                                            a.getEffectiveTo(),
                                            today));

            if (!departmentMatched) {
                continue;
            }


            boolean jurisdictionMatched =
                    jurisdictionAssignmentRepository
                            .findByEmployeeProfileIdAndAssignmentStatus(
                                    employeeId, "ACTIVE")
                            .stream()
                            .anyMatch(a ->
                                    isJurisdictionMatched(a, location)
                                    && isEffectiveToday(
                                            a.getEffectiveFrom(),
                                            a.getEffectiveTo(),
                                            today));

            if (!jurisdictionMatched) {
                continue;
            }

            
long workload =
        assignmentRepository
                .countByEmployeeProfileIdAndAssignmentStatusIn(
                        employeeId,
                        ACTIVE_STATUSES
                );

LocalDateTime lastAssignedAt =
        assignmentRepository
                .findByEmployeeProfileIdOrderByAssignedAtDesc(employeeId)
                .stream()
                .findFirst()
                .map(GrievanceAssignmentBO::getAssignedAt)
                .orElse(null);

boolean betterCandidate = workload < minimumWorkload;

if (workload == minimumWorkload) {

    if (selectedEmployee == null) {
        betterCandidate = true;
    } else if (lastAssignedAt == null) {
        betterCandidate = selectedLastAssignedAt != null;
    } else if (selectedLastAssignedAt != null) {
        betterCandidate =
                lastAssignedAt.isBefore(selectedLastAssignedAt);
    }
}

if (betterCandidate) {
    minimumWorkload = workload;
    selectedEmployee = employee;
    selectedLastAssignedAt = lastAssignedAt;
}

        }

        if (selectedEmployee == null) {
            throw new RuntimeException(
                    "No available employee found with matching department "
                    + "and geographic jurisdiction");
        }

        // Save assignment

        GrievanceAssignmentBO assignment =
                new GrievanceAssignmentBO();

        assignment.setGrievanceId(grievanceId);
        assignment.setEmployeeProfileId(selectedEmployee.getId());
        assignment.setAssignedByUserId(admin.getId());
        assignment.setAssignmentType("AUTO");
        assignment.setAssignmentStatus("ACTIVE");
        assignment.setAssignedAt(LocalDateTime.now());
        assignment.setAssignmentRemarks(
                "Automatically assigned based on department, "
                + "geographic jurisdiction, availability and workload");

        GrievanceAssignmentBO saved =
                assignmentRepository.save(assignment);

        saveHistory(
                saved.getId(),
                "AUTO_ASSIGNED",
                null,
                saved.getEmployeeProfileId(),
                admin.getId(),
                "Automatic assignment based on department, "
                + "jurisdiction, availability and minimum workload"
        );

        notificationService.createNotification(
        selectedEmployee.getUserId(),
        "New Grievance Assigned",
        "A new grievance has been automatically assigned to you. Grievance ID: "
                + grievanceId,
        "ASSIGNMENT",
        grievanceId
);
        return convertToVO(saved);
    }

    // RESOLVE GRIEVANCE LOCATION NAMES INTO IDs

    private GrievanceLocation resolveGrievanceLocation(
            GrievanceBO grievance) {

        StateBO state =
                stateRepository.findByStateNameIgnoreCase("Andhra Pradesh")
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Andhra Pradesh state not found"));

        if (!Boolean.TRUE.equals(state.getActive())) {
            throw new RuntimeException(
                    "Andhra Pradesh state is inactive");
        }

        Long districtId = null;
        Long mandalId = null;
        Long villageId = null;
        Long localBodyId = null;

        String districtName = grievance.getDistrict();
        String mandalName = grievance.getMandal();
        String villageName = grievance.getVillage();

        DistrictBO district = null;
        MandalBO mandal = null;
        VillageBO village = null;

        if (districtName != null && !districtName.isBlank()) {

            district = districtRepository
                    .findByDistrictNameIgnoreCaseAndState_IdAndActiveTrue(
                            districtName.trim(), state.getId())
                    .orElseThrow(() -> new RuntimeException(
                            "District not found: " + districtName));

            districtId = district.getId();
        }

        if (mandalName != null && !mandalName.isBlank()) {

            if (districtId == null) {
                throw new RuntimeException(
                        "District is required to identify the grievance mandal");
            }

            mandal = mandalRepository
                    .findByMandalNameIgnoreCaseAndDistrict_IdAndActiveTrue(
                            mandalName.trim(), districtId)
                    .orElseThrow(() -> new RuntimeException(
                            "Mandal not found: " + mandalName));

            mandalId = mandal.getId();
        }

        if (villageName != null && !villageName.isBlank()) {

            if (mandalId == null) {
                throw new RuntimeException(
                        "District and mandal are required to identify the grievance village");
            }

            village = villageRepository
                    .findByVillageNameIgnoreCaseAndMandal_IdAndActiveTrue(
                            villageName.trim(), mandalId)
                    .orElseThrow(() -> new RuntimeException(
                            "Village not found: " + villageName));

            villageId = village.getId();

            if (village.getLocalBody() != null) {
                localBodyId = village.getLocalBody().getId();
            }
        }

        return new GrievanceLocation(
                state.getId(),
                districtId,
                mandalId,
                villageId,
                localBodyId
        );
    }

    // MATCH EMPLOYEE JURISDICTION

    private boolean isJurisdictionMatched(
            EmployeeJurisdictionAssignmentBO assignment,
            GrievanceLocation location) {

        if (!location.stateId().equals(assignment.getStateId())) {
            return false;
        }

        String type = assignment.getJurisdictionType();

        if (type == null) {
            return false;
        }

        return switch (type.toUpperCase()) {

            case "STATE" -> true;

            case "DISTRICT" ->
                    location.districtId() != null
                    && location.districtId().equals(
                            assignment.getDistrictId());

            case "MANDAL" ->
                    location.mandalId() != null
                    && location.mandalId().equals(
                            assignment.getMandalId());

            case "LOCAL_BODY" ->
                    location.localBodyId() != null
                    && location.localBodyId().equals(
                            assignment.getLocalBodyId());

            case "VILLAGE" ->
                    location.villageId() != null
                    && location.villageId().equals(
                            assignment.getVillageId());

            // GrievanceBO currently has no ward field.
            case "WARD" -> false;

            default -> false;
        };
    }

    // CHECK ASSIGNMENT EFFECTIVE DATES

    private boolean isEffectiveToday(
            LocalDate effectiveFrom,
            LocalDate effectiveTo,
            LocalDate today) {

        return effectiveFrom != null
                && !effectiveFrom.isAfter(today)
                && (effectiveTo == null
                    || !effectiveTo.isBefore(today));
    }

    private record GrievanceLocation(
            Long stateId,
            Long districtId,
            Long mandalId,
            Long villageId,
            Long localBodyId) {
    }

    // TRANSFER ASSIGNMENT

    @Transactional
    public GrievanceAssignmentVO transferGrievance(
            Long assignmentId,
            GrievanceAssignmentVO vo,
            String adminEmail) {

        if (vo.getEmployeeProfileId() == null) {
            throw new RuntimeException("New employee ID is required");
        }

        if (vo.getTransferReason() == null ||
                vo.getTransferReason().isBlank()) {
            throw new RuntimeException("Transfer reason is required");
        }

        UserBO admin = getUser(adminEmail);

        GrievanceAssignmentBO oldAssignment =
                assignmentRepository.findById(assignmentId)
                        .orElseThrow(() ->
                                new RuntimeException("Assignment not found"));

        lockGrievance(oldAssignment.getGrievanceId());

        if (!ACTIVE_STATUSES.contains(
                oldAssignment.getAssignmentStatus())) {
            throw new RuntimeException(
                    "Only active or accepted assignments can be transferred");
        }

        if (oldAssignment.getEmployeeProfileId()
                .equals(vo.getEmployeeProfileId())) {
            throw new RuntimeException(
                    "Cannot transfer to the same employee");
        }

        validateEmployee(vo.getEmployeeProfileId());

        Long previousEmployeeId =
                oldAssignment.getEmployeeProfileId();

        oldAssignment.setAssignmentStatus("TRANSFERRED");
        oldAssignment.setTransferReason(vo.getTransferReason());

        assignmentRepository.save(oldAssignment);

        GrievanceAssignmentBO newAssignment =
                new GrievanceAssignmentBO();

        newAssignment.setGrievanceId(oldAssignment.getGrievanceId());
        newAssignment.setEmployeeProfileId(vo.getEmployeeProfileId());
        newAssignment.setAssignedByUserId(admin.getId());
        newAssignment.setAssignmentType("MANUAL");
        newAssignment.setAssignmentStatus("ACTIVE");
        newAssignment.setAssignedAt(LocalDateTime.now());
        newAssignment.setTransferReason(vo.getTransferReason());
        newAssignment.setAssignmentRemarks(vo.getAssignmentRemarks());

        GrievanceAssignmentBO saved =
                assignmentRepository.save(newAssignment);

        saveHistory(
                saved.getId(),
                "TRANSFERRED",
                previousEmployeeId,
                saved.getEmployeeProfileId(),
                admin.getId(),
                vo.getTransferReason()
        );

        EmployeeProfileBO newEmployee =
        employeeProfileRepository.findById(saved.getEmployeeProfileId())
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));

notificationService.createNotification(
        newEmployee.getUserId(),
        "Grievance Transferred To You",
        "A grievance has been transferred and assigned to you. Grievance ID: "
                + saved.getGrievanceId(),
        "ASSIGNMENT",
        saved.getGrievanceId()
);

        return convertToVO(saved);
    }

    // EMPLOYEE ACCEPT ASSIGNMENT

    @Transactional
    public GrievanceAssignmentVO acceptAssignment(
            Long assignmentId,
            String employeeEmail) {

        UserBO employeeUser = getUser(employeeEmail);

        GrievanceAssignmentBO assignment =
                assignmentRepository.findById(assignmentId)
                        .orElseThrow(() ->
                                new RuntimeException("Assignment not found"));

        lockGrievance(assignment.getGrievanceId());

        EmployeeProfileBO employee =
                employeeProfileRepository
                        .findById(assignment.getEmployeeProfileId())
                        .orElseThrow(() ->
                                new RuntimeException("Employee not found"));

        if (!employee.getUserId().equals(employeeUser.getId())) {
            throw new RuntimeException(
                    "You are not authorized to accept this assignment");
        }

        if (!"ACTIVE".equals(assignment.getAssignmentStatus())) {
            throw new RuntimeException(
                    "Only active assignments can be accepted");
        }

        assignment.setAssignmentStatus("ACCEPTED");
        assignment.setAcceptedAt(LocalDateTime.now());

        GrievanceAssignmentBO saved =
                assignmentRepository.save(assignment);

        saveHistory(
                saved.getId(),
                "ACCEPTED",
                saved.getEmployeeProfileId(),
                saved.getEmployeeProfileId(),
                employeeUser.getId(),
                "Employee accepted the assignment"
        );

        return convertToVO(saved);
    }

    // GET GRIEVANCE ASSIGNMENT HISTORY

    public List<GrievanceAssignmentVO> getGrievanceHistory(
            Integer grievanceId) {

        return assignmentRepository
                .findByGrievanceIdOrderByAssignedAtDesc(grievanceId)
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    // GET EMPLOYEE ASSIGNMENTS

    public List<GrievanceAssignmentVO> getEmployeeAssignments(
            Long employeeProfileId) {

        return assignmentRepository
                .findByEmployeeProfileIdOrderByAssignedAtDesc(
                        employeeProfileId)
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    // GET ACTION HISTORY FOR AN ASSIGNMENT

    public List<GrievanceAssignmentHistoryBO> getAssignmentActionHistory(
            Long assignmentId) {

        if (!assignmentRepository.existsById(assignmentId)) {
            throw new RuntimeException("Assignment not found");
        }

        return historyRepository
                .findByAssignmentIdOrderByActionAtDesc(assignmentId);
    }

    // CHECK EXISTING ACTIVE ASSIGNMENT

    private boolean hasActiveAssignment(Integer grievanceId) {

        return assignmentRepository
                .existsByGrievanceIdAndAssignmentStatusIn(
                        grievanceId,
                        ACTIVE_STATUSES);
    }

    // LOCK GRIEVANCE USING JPA

    private GrievanceBO lockGrievance(Integer grievanceId) {

        return grievanceRepository.findByIdForUpdate(grievanceId)
                .orElseThrow(() ->
                        new RuntimeException("Grievance not found"));
    }

    // GET USER

    private UserBO getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // VALIDATE EMPLOYEE

    private void validateEmployee(Long employeeProfileId) {

        EmployeeProfileBO employee =
                employeeProfileRepository.findById(employeeProfileId)
                        .orElseThrow(() ->
                                new RuntimeException("Employee not found"));

        if (!"ACTIVE".equalsIgnoreCase(
                employee.getEmploymentStatus())) {
            throw new RuntimeException("Employee is not active");
        }

        if (!isEmployeeAvailable(employeeProfileId)) {
            throw new RuntimeException(
                    "Employee is currently not available");
        }
    }

    // CHECK EMPLOYEE AVAILABILITY

    private boolean isEmployeeAvailable(Long employeeProfileId) {

        return availabilityRepository
                .findTopByEmployeeProfile_IdAndEffectiveToIsNullOrderByEffectiveFromDesc(
                        employeeProfileId)
                .map(EmployeeAvailabilityBO::getAvailabilityStatus)
                .map(status -> "AVAILABLE".equalsIgnoreCase(status))
                .orElse(true);
    }

    // SAVE ASSIGNMENT HISTORY USING JPA

    private void saveHistory(
            Long assignmentId,
            String actionType,
            Long previousEmployeeId,
            Long newEmployeeId,
            Long actionByUserId,
            String reason) {

        GrievanceAssignmentHistoryBO history =
                new GrievanceAssignmentHistoryBO();

        history.setAssignmentId(assignmentId);
        history.setActionType(actionType);
        history.setPreviousEmployeeProfileId(previousEmployeeId);
        history.setNewEmployeeProfileId(newEmployeeId);
        history.setActionByUserId(actionByUserId);
        history.setActionReason(reason);

        historyRepository.save(history);
    }

    // CONVERT ENTITY TO VO

    private GrievanceAssignmentVO convertToVO(
            GrievanceAssignmentBO entity) {

        GrievanceAssignmentVO vo =
                new GrievanceAssignmentVO();

        vo.setId(entity.getId());
        vo.setGrievanceId(entity.getGrievanceId());
        vo.setEmployeeProfileId(entity.getEmployeeProfileId());
        vo.setAssignedByUserId(entity.getAssignedByUserId());
        vo.setAssignmentType(entity.getAssignmentType());
        vo.setAssignmentStatus(entity.getAssignmentStatus());
        vo.setAssignedAt(entity.getAssignedAt());
        vo.setAcceptedAt(entity.getAcceptedAt());
        vo.setCompletedAt(entity.getCompletedAt());
        vo.setTransferReason(entity.getTransferReason());
        vo.setAssignmentRemarks(entity.getAssignmentRemarks());

        return vo;
    }
}
