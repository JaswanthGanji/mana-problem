
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manaproblem.backend.bo.NotificationBO;

@Repository
public interface NotificationRepository
        extends JpaRepository<NotificationBO, Long> {

    List<NotificationBO> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<NotificationBO> findByUserIdAndReadStatusFalse(Long userId);

    Optional<NotificationBO> findByIdAndUserId(Long id, Long userId);

    long countByUserIdAndReadStatusFalse(Long userId);
}
