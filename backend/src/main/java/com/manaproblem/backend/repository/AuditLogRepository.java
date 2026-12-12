
package com.manaproblem.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.AuditLogBO;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLogBO, Long> {

    List<AuditLogBO> findAllByOrderByCreatedAtDesc();

    List<AuditLogBO> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<AuditLogBO> findByModuleOrderByCreatedAtDesc(String module);

    List<AuditLogBO> findByUserIdAndModuleOrderByCreatedAtDesc(
            Long userId, String module);
}
