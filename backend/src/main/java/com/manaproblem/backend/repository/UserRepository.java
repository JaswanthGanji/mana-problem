
package com.manaproblem.backend.repository;

import com.manaproblem.backend.bo.UserBO;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface UserRepository extends JpaRepository<UserBO, Long> {

    Optional<UserBO> findByEmail(String email);

    boolean existsByEmail(String email);

    List<UserBO> findByRole(String role);

    long countByRole(String role);

    Optional<UserBO> findByIdAndRole(Long id, String role);
}
