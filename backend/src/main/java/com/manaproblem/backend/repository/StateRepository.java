
package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manaproblem.backend.bo.StateBO;

public interface StateRepository extends JpaRepository<StateBO, Long> {

    Optional<StateBO> findByStateCode(String stateCode);

    Optional<StateBO> findByStateNameIgnoreCase(String stateName);

    List<StateBO> findByActiveTrueOrderByStateNameAsc();

    boolean existsByStateCode(String stateCode);
}
