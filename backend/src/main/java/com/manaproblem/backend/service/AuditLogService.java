
package com.manaproblem.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.AuditLogBO;
import com.manaproblem.backend.repository.AuditLogRepository;
import com.manaproblem.backend.vo.AuditLogVO;

@Service
@Transactional
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void recordAction(
            Long userId,
            String userEmail,
            String userRole,
            String module,
            String action,
            String description,
            String referenceId) {

        AuditLogBO log = new AuditLogBO();

        log.setUserId(userId);
        log.setUserEmail(userEmail);
        log.setUserRole(userRole);
        log.setModule(module);
        log.setAction(action);
        log.setDescription(description);
        log.setReferenceId(referenceId);

        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public List<AuditLogVO> getAllAuditLogs() {
        return auditLogRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditLogVO> getUserAuditLogs(Long userId) {
        return auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditLogVO> getLogsByModule(String module) {
        return auditLogRepository.findByModuleOrderByCreatedAtDesc(module)
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    private AuditLogVO convertToVO(AuditLogBO bo) {

        AuditLogVO vo = new AuditLogVO();

        vo.setId(bo.getId());
        vo.setUserId(bo.getUserId());
        vo.setUserEmail(bo.getUserEmail());
        vo.setUserRole(bo.getUserRole());
        vo.setModule(bo.getModule());
        vo.setAction(bo.getAction());
        vo.setDescription(bo.getDescription());
        vo.setReferenceId(bo.getReferenceId());
        vo.setCreatedAt(bo.getCreatedAt());

        return vo;
    }
}
