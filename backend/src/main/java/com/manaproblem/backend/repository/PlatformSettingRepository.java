package com.manaproblem.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manaproblem.backend.bo.PlatformSettingBO;

public interface PlatformSettingRepository
        extends JpaRepository<PlatformSettingBO, Long> {

    Optional<PlatformSettingBO> findBySettingKey(String settingKey);

    List<PlatformSettingBO> findByActiveTrueOrderBySettingKeyAsc();

    boolean existsBySettingKeyIgnoreCase(String settingKey);
}