
package com.manaproblem.backend.service;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.vo.GrievanceVO;
import org.springframework.transaction.annotation.Transactional;
import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;

@Service
public class GrievanceService extends BaseService {

    @Autowired
    private GrievanceRepository grievanceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private GrievanceSlaService grievanceSlaService;


@Autowired
private NotificationService notificationService;



    @Transactional
    public GrievanceVO createGrievance(GrievanceVO vo, String email) {

        UserBO user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                    )
                );
        if (!"CITIZEN".equals(user.getRole())) {
    throw new ResponseStatusException(
            HttpStatus.FORBIDDEN,
            "Only citizens can submit grievances");
}

        GrievanceBO bo = new GrievanceBO();
        GrievanceVO gvo = new GrievanceVO();

        copyProperties(
            vo,
            bo,
            "id",
            "grievanceId",
            "status",
            "createdAt",
            "userId"
        );

        bo.setUser(user);

        bo.setGrievanceId(
            "MP-" + UUID.randomUUID().toString()
                    .replace("-", "").substring(0, 12).toUpperCase()
        );

        bo.setStatus("Submitted");

       GrievanceBO savedBO = grievanceRepository.save(bo);

grievanceSlaService.createSla(savedBO.getId());

notificationService.createNotification(
        user.getId(),
        "Grievance Submitted Successfully",
        "Your grievance " + savedBO.getGrievanceId()
                + " has been submitted successfully.",
        "GRIEVANCE",
        savedBO.getId()
);

copyProperties(savedBO, gvo);
        gvo.setUserId(user.getId());

        return gvo;
    }


    // 2. FIND ALL GRIEVANCES
   public List<GrievanceVO> findAllGrievances(String email) {

    UserBO user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
                )
            );

    List<GrievanceBO> boList;

    if ("SUPER_ADMIN".equals(user.getRole())) {

        boList = grievanceRepository.findAll();

    } else if ("ADMIN".equals(user.getRole())) {

        if (user.getDepartmentId() == null) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No department assigned to this Admin"
            );
        }

        DepartmentBO department = departmentRepository
                .findById(user.getDepartmentId())
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Assigned Department not found"
                    )
                );

        boList = grievanceRepository
                .findAllByDepartmentIgnoreCase(
                    department.getDepartmentName()
                );

    } else if ("CITIZEN".equals(user.getRole())) {

        boList = grievanceRepository.findAllByUser_Id(user.getId());

    } else {

        throw new ResponseStatusException(
            HttpStatus.FORBIDDEN,
            "Access denied"
        );
    }

    List<GrievanceVO> voList = new ArrayList<>();

    for (GrievanceBO bo : boList) {

        GrievanceVO vo = new GrievanceVO();

        copyProperties(bo, vo);

        if (bo.getUser() != null) {
            vo.setUserId(bo.getUser().getId());
        }

        voList.add(vo);
    }

    return voList;
}


    // 3. FIND GRIEVANCE BY DATABASE ID
   public GrievanceVO findGrievanceById(Integer id, String email) {

    GrievanceBO bo = getAuthorizedGrievance(id, email, true);

    GrievanceVO vo = new GrievanceVO();
    copyProperties(bo, vo);

    if (bo.getUser() != null) {
        vo.setUserId(bo.getUser().getId());
    }

    return vo;
}


    // 4. FIND GRIEVANCE BY TRACKING ID
    public GrievanceVO findByGrievanceId(
        String grievanceId, String email) {

    UserBO user = getCurrentUser(email);

    GrievanceBO bo = grievanceRepository
            .findByGrievanceId(grievanceId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Grievance not found"));

    validateGrievanceAccess(bo, user, true);

    GrievanceVO vo = new GrievanceVO();
    copyProperties(bo, vo);

    if (bo.getUser() != null) {
        vo.setUserId(bo.getUser().getId());
    }

    return vo;
}


    // 5. UPDATE GRIEVANCE
    public GrievanceVO updateGrievance(
        Integer id, GrievanceVO vo, String email) {

    GrievanceBO bo = getAuthorizedGrievance(id, email, false);

    copyProperties(
        vo,
        bo,
        "id",
        "grievanceId",
        "status",
        "createdAt",
        "userId",
        "department",
        "user"
    );

    GrievanceBO updatedBO = grievanceRepository.save(bo);

    GrievanceVO updatedVO = new GrievanceVO();
    copyProperties(updatedBO, updatedVO);

    return updatedVO;
}


 
@Transactional
public GrievanceVO updateStatus(
        Integer id, String status, String email) {

    // 1. Validate current user
    UserBO currentUser = getCurrentUser(email);

    String role = currentUser.getRole();

    if (!"ADMIN".equals(role) && !"SUPER_ADMIN".equals(role)) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only Admin or Super Admin can update grievance status"
        );
    }

    // 2. Validate status
    if (status == null || status.isBlank()) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Status is required"
        );
    }

    String requestedStatus = status.trim();

    List<String> allowedStatuses = List.of(
            "Submitted",
            "Under Review",
            "In Progress",
            "Resolved",
            "Rejected"
    );

    String newStatus = allowedStatuses.stream()
            .filter(s -> s.equalsIgnoreCase(requestedStatus))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid grievance status"
            ));

    // 3. Verify grievance access
    GrievanceBO bo = getAuthorizedGrievance(
            id, email, false
    );

    // 4. Check whether status actually changed
    String oldStatus = bo.getStatus();

    if (newStatus.equalsIgnoreCase(oldStatus)) {
        GrievanceVO vo = new GrievanceVO();
        copyProperties(bo, vo);

        if (bo.getUser() != null) {
            vo.setUserId(bo.getUser().getId());
        }

        return vo;
    }

    // 5. Ensure grievance belongs to a citizen
    if (bo.getUser() == null) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Grievance is not linked to a citizen"
        );
    }

    // 6. Update grievance
    bo.setStatus(newStatus);

    GrievanceBO updatedBO = grievanceRepository.save(bo);

    // 7. Notify citizen
    notificationService.createNotification(
            updatedBO.getUser().getId(),
            "Grievance Status Updated",
            "Your grievance " + updatedBO.getGrievanceId()
                    + " status has been changed from "
                    + oldStatus + " to " + newStatus + ".",
            "GRIEVANCE",
            updatedBO.getId()
    );

    // 8. Return updated grievance
    GrievanceVO vo = new GrievanceVO();
    copyProperties(updatedBO, vo);

    vo.setUserId(updatedBO.getUser().getId());

    return vo;
}


    // 7. DELETE GRIEVANCE
    public String deleteGrievance(Integer id, String email) {

    GrievanceBO bo = getAuthorizedGrievance(id, email, false);

    grievanceRepository.delete(bo);

    return "Grievance deleted successfully";
}


    // 8. COUNT GRIEVANCES
   public long countGrievances(String email) {

    UserBO user = getCurrentUser(email);

    if ("SUPER_ADMIN".equals(user.getRole())) {
        return grievanceRepository.count();
    }

    if ("ADMIN".equals(user.getRole())) {

        if (user.getDepartmentId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No department assigned to this Admin");
        }

        DepartmentBO department = departmentRepository
                .findById(user.getDepartmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department not found"));

        return grievanceRepository.countByDepartmentIgnoreCase(
                department.getDepartmentName());
    }

    if ("CITIZEN".equals(user.getRole())) {
        return grievanceRepository.countByUser_Id(user.getId());
    }

    throw new ResponseStatusException(
            HttpStatus.FORBIDDEN, "Access denied");
}

   public List<GrievanceVO> findGrievancesByUserId(
        Long userId, String email) {

    UserBO user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
                )
            );

    if (!user.getId().equals(userId)) {
        throw new ResponseStatusException(
            HttpStatus.FORBIDDEN,
            "You can only view your own grievances"
        );
    }

    List<GrievanceBO> boList =
            grievanceRepository.findAllByUser_Id(user.getId());

    List<GrievanceVO> voList = new ArrayList<>();

    for (GrievanceBO bo : boList) {
        GrievanceVO vo = new GrievanceVO();
        copyProperties(bo, vo);
        vo.setUserId(user.getId());
        voList.add(vo);
    }

    return voList;
}

private UserBO getCurrentUser(String email) {
    return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found"));
}

private void validateGrievanceAccess(
        GrievanceBO grievance,
        UserBO user,
        boolean allowCitizen) {

    String role = user.getRole();

    if ("SUPER_ADMIN".equals(role)) {
        return;
    }

    if ("ADMIN".equals(role)) {

        if (user.getDepartmentId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No department assigned to this Admin");
        }

        DepartmentBO department = departmentRepository
                .findById(user.getDepartmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Department not found"));

        if (grievance.getDepartment() == null ||
                !department.getDepartmentName().equalsIgnoreCase(
                        grievance.getDepartment())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access grievances from another department");
        }

        return;
    }

    if ("CITIZEN".equals(role) && allowCitizen) {

        if (grievance.getUser() == null ||
                !grievance.getUser().getId().equals(user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only access your own grievances");
        }

        return;
    }

    throw new ResponseStatusException(
            HttpStatus.FORBIDDEN, "Access denied");
}

private GrievanceBO getAuthorizedGrievance(
        Integer id, String email, boolean allowCitizen) {

    UserBO user = getCurrentUser(email);

    GrievanceBO grievance = grievanceRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Grievance not found"));

    validateGrievanceAccess(grievance, user, allowCitizen);

    return grievance;
}



}
