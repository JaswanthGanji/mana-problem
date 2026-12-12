package com.manaproblem.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.PlatformSettingService;
import com.manaproblem.backend.vo.PlatformSettingVO;

import java.security.Principal;

@RestController
@RequestMapping("/api/admin/settings")
@CrossOrigin(origins = "*")
public class PlatformSettingController {

    private final PlatformSettingService settingService;

    public PlatformSettingController(
            PlatformSettingService settingService) {
        this.settingService = settingService;
    }

    @PostMapping
    public PlatformSettingVO createSetting(
            @RequestBody PlatformSettingVO vo,
            Principal principal) {

        return settingService.createSetting(
                vo, principal.getName());
    }

    @GetMapping
    public List<PlatformSettingVO> getAllSettings(
            Principal principal) {

        return settingService.getAllSettings(
                principal.getName());
    }

    @GetMapping("/active")
    public List<PlatformSettingVO> getActiveSettings() {

        return settingService.getActiveSettings();
    }

    @GetMapping("/{key}")
    public PlatformSettingVO getSetting(
            @PathVariable String key,
            Principal principal) {

        return settingService.getSetting(
                key, principal.getName());
    }

    @PutMapping("/{id}")
    public PlatformSettingVO updateSetting(
            @PathVariable Long id,
            @RequestBody PlatformSettingVO vo,
            Principal principal) {

        return settingService.updateSetting(
                id, vo, principal.getName());
    }

    @PatchMapping("/{id}/active")
    public PlatformSettingVO updateActiveStatus(
            @PathVariable Long id,
            @RequestParam Boolean active,
            Principal principal) {

        return settingService.updateActiveStatus(
                id, active, principal.getName());
    }
}