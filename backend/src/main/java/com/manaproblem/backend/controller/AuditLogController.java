
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.service.AuditLogService;
import com.manaproblem.backend.vo.AuditLogVO;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;
    private final UserRepository userRepository;

    public AuditLogController(
            AuditLogService auditLogService,
            UserRepository userRepository) {
        this.auditLogService = auditLogService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<AuditLogVO> getAllLogs(Principal principal) {

        UserBO user = getCurrentUser(principal);

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Admin access required");
        }

        return auditLogService.getAllAuditLogs();
    }

    @GetMapping("/my-logs")
    public List<AuditLogVO> getMyLogs(Principal principal) {

        UserBO user = getCurrentUser(principal);

        return auditLogService.getUserAuditLogs(user.getId());
    }

    @GetMapping("/module/{module}")
    public List<AuditLogVO> getLogsByModule(
            @PathVariable String module,
            Principal principal) {

        UserBO user = getCurrentUser(principal);

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Admin access required");
        }

        return auditLogService.getLogsByModule(module);
    }

    private UserBO getCurrentUser(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Login required");
        }

        return userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));
    }
}
