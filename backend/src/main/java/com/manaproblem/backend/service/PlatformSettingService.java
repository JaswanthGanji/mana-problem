package com.manaproblem.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.PlatformSettingBO;
import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.PlatformSettingRepository;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.vo.PlatformSettingVO;

@Service
public class PlatformSettingService {

    private final PlatformSettingRepository settingRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public PlatformSettingService(
            PlatformSettingRepository settingRepository,
            UserRepository userRepository,
            AuditLogService auditLogService) {

        this.settingRepository = settingRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public PlatformSettingVO createSetting(
            PlatformSettingVO vo, String adminEmail) {

        UserBO admin = getAdmin(adminEmail);

        if (vo.getSettingKey() == null
                || vo.getSettingKey().isBlank()
                || vo.getSettingValue() == null
                || vo.getSettingValue().isBlank()) {
            throw new RuntimeException(
                    "Setting key and value are required");
        }

        String key = vo.getSettingKey().trim().toUpperCase();

        if (settingRepository.existsBySettingKeyIgnoreCase(key)) {
            throw new RuntimeException("Setting key already exists");
        }

        PlatformSettingBO setting = new PlatformSettingBO();
        setting.setSettingKey(key);
        setting.setSettingValue(vo.getSettingValue().trim());
        setting.setDescription(vo.getDescription());
        setting.setActive(true);

        setting = settingRepository.save(setting);

        auditLogService.recordAction(
                admin.getId(),
                adminEmail,
                admin.getRole(),
                "PLATFORM_SETTINGS",
                "CREATE",
                "Created platform setting: " + key,
                String.valueOf(setting.getId()));

        return convertToVO(setting);
    }

    public List<PlatformSettingVO> getAllSettings(String adminEmail) {

        getAdmin(adminEmail);

        return settingRepository.findAll()
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    public List<PlatformSettingVO> getActiveSettings() {

        return settingRepository.findByActiveTrueOrderBySettingKeyAsc()
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    public PlatformSettingVO getSetting(
            String settingKey, String adminEmail) {

        getAdmin(adminEmail);

        PlatformSettingBO setting = settingRepository
                .findBySettingKey(settingKey.trim().toUpperCase())
                .orElseThrow(() ->
                        new RuntimeException("Setting not found"));

        return convertToVO(setting);
    }

    @Transactional
    public PlatformSettingVO updateSetting(
            Long id, PlatformSettingVO vo, String adminEmail) {

        UserBO admin = getAdmin(adminEmail);

        PlatformSettingBO setting = settingRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Setting not found"));

        if (vo.getSettingValue() == null
                || vo.getSettingValue().isBlank()) {
            throw new RuntimeException("Setting value is required");
        }

        setting.setSettingValue(vo.getSettingValue().trim());

        if (vo.getDescription() != null) {
            setting.setDescription(vo.getDescription());
        }

        setting = settingRepository.save(setting);

        auditLogService.recordAction(
                admin.getId(),
                adminEmail,
                admin.getRole(),
                "PLATFORM_SETTINGS",
                "UPDATE",
                "Updated platform setting: " + setting.getSettingKey(),
                String.valueOf(id));

        return convertToVO(setting);
    }

    @Transactional
    public PlatformSettingVO updateActiveStatus(
            Long id, Boolean active, String adminEmail) {

        UserBO admin = getAdmin(adminEmail);

        if (active == null) {
            throw new RuntimeException("Active status is required");
        }

        PlatformSettingBO setting = settingRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Setting not found"));

        setting.setActive(active);
        setting = settingRepository.save(setting);

        auditLogService.recordAction(
                admin.getId(),
                adminEmail,
                admin.getRole(),
                "PLATFORM_SETTINGS",
                "UPDATE_STATUS",
                "Changed setting status: " + setting.getSettingKey(),
                String.valueOf(id));

        return convertToVO(setting);
    }

    public String getSettingValue(String key, String defaultValue) {

        return settingRepository.findBySettingKey(key.toUpperCase())
                .filter(setting -> Boolean.TRUE.equals(setting.getActive()))
                .map(PlatformSettingBO::getSettingValue)
                .orElse(defaultValue);
    }

    private UserBO getAdmin(String email) {

    UserBO user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException("User not found"));

    if (!"SUPER_ADMIN".equalsIgnoreCase(user.getRole())) {
        throw new RuntimeException("Access denied. Super Admin only.");
    }

    return user;
}

    private PlatformSettingVO convertToVO(PlatformSettingBO setting) {

        PlatformSettingVO vo = new PlatformSettingVO();

        vo.setId(setting.getId());
        vo.setSettingKey(setting.getSettingKey());
        vo.setSettingValue(setting.getSettingValue());
        vo.setDescription(setting.getDescription());
        vo.setActive(setting.getActive());
        vo.setCreatedAt(setting.getCreatedAt());
        vo.setUpdatedAt(setting.getUpdatedAt());

        return vo;
    }
}