
package com.manaproblem.backend.controller;

import com.manaproblem.backend.service.ServiceCatalogService;
import com.manaproblem.backend.vo.ServiceCatalogVO;

import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-catalog")
@CrossOrigin(origins = "http://localhost:5173")
public class ServiceCatalogController {

    private final ServiceCatalogService catalogService;

    public ServiceCatalogController(ServiceCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    // Public: Citizens can view active services
    @GetMapping("/active")
    public List<ServiceCatalogVO> getActiveServices() {
        return catalogService.getActiveServices();
    }

    @GetMapping("/category/{category}")
    public List<ServiceCatalogVO> getByCategory(
            @PathVariable String category) {
        return catalogService.getByCategory(category);
    }

    @GetMapping("/department/{department}")
    public List<ServiceCatalogVO> getByDepartment(
            @PathVariable String department) {
        return catalogService.getByDepartment(department);
    }

    // Admin APIs
    @GetMapping("/admin/all")
    public List<ServiceCatalogVO> getAllServices(Principal principal) {
        return catalogService.getAllServices(principal.getName());
    }

    @PostMapping("/admin")
    public ServiceCatalogVO createService(
            @RequestBody ServiceCatalogVO vo,
            Principal principal) {
        return catalogService.createService(vo, principal.getName());
    }

    @PutMapping("/admin/{id}")
    public ServiceCatalogVO updateService(
            @PathVariable Long id,
            @RequestBody ServiceCatalogVO vo,
            Principal principal) {
        return catalogService.updateService(id, vo, principal.getName());
    }

    @PatchMapping("/admin/{id}/active")
    public ServiceCatalogVO updateActiveStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body,
            Principal principal) {
        return catalogService.updateActiveStatus(
                id, body.get("active"), principal.getName());
    }
}
