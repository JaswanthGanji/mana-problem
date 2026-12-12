
package com.manaproblem.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.GeographyService;
import com.manaproblem.backend.vo.*;

@RestController
@RequestMapping("/api/geography")
public class GeographyController {

    private final GeographyService geographyService;

    public GeographyController(GeographyService geographyService) {
        this.geographyService = geographyService;
    }

    // ---------------- STATES ----------------

    @GetMapping("/states")
    public ResponseEntity<List<StateVO>> getAllStates() {
        return ResponseEntity.ok(geographyService.getAllStates());
    }

    @GetMapping("/states/active")
    public ResponseEntity<List<StateVO>> getActiveStates() {
        return ResponseEntity.ok(geographyService.getActiveStates());
    }

    @PostMapping("/states")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<StateVO> createState(@RequestBody StateVO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(geographyService.createState(request));
    }

    // ---------------- DISTRICTS ----------------

    @GetMapping("/states/{stateId}/districts")
    public ResponseEntity<List<DistrictVO>> getDistricts(
            @PathVariable Long stateId) {
        return ResponseEntity.ok(geographyService.getDistricts(stateId));
    }

    @PostMapping("/districts")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<DistrictVO> createDistrict(
            @RequestBody DistrictVO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(geographyService.createDistrict(request));
    }

    // ---------------- MANDALS ----------------

    @GetMapping("/districts/{districtId}/mandals")
    public ResponseEntity<List<MandalVO>> getMandals(
            @PathVariable Long districtId) {
        return ResponseEntity.ok(geographyService.getMandals(districtId));
    }

    @PostMapping("/mandals")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<MandalVO> createMandal(
            @RequestBody MandalVO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(geographyService.createMandal(request));
    }

    // ---------------- LOCAL BODIES ----------------

    @GetMapping("/districts/{districtId}/local-bodies")
    public ResponseEntity<List<LocalBodyVO>> getLocalBodies(
            @PathVariable Long districtId) {
        return ResponseEntity.ok(geographyService.getLocalBodies(districtId));
    }

    @PostMapping("/local-bodies")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<LocalBodyVO> createLocalBody(
            @RequestBody LocalBodyVO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(geographyService.createLocalBody(request));
    }

    // ---------------- VILLAGES ----------------

    @GetMapping("/mandals/{mandalId}/villages")
    public ResponseEntity<List<VillageVO>> getVillages(
            @PathVariable Long mandalId) {
        return ResponseEntity.ok(geographyService.getVillages(mandalId));
    }

    @PostMapping("/villages")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<VillageVO> createVillage(
            @RequestBody VillageVO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(geographyService.createVillage(request));
    }

    // ---------------- WARDS ----------------

    @GetMapping("/local-bodies/{localBodyId}/wards")
    public ResponseEntity<List<WardVO>> getWards(
            @PathVariable Long localBodyId) {
        return ResponseEntity.ok(geographyService.getWards(localBodyId));
    }

    @PostMapping("/wards")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<WardVO> createWard(
            @RequestBody WardVO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(geographyService.createWard(request));
    }

    // ---------------- CONSTITUENCIES ----------------

    @GetMapping("/states/{stateId}/constituencies")
    public ResponseEntity<List<ConstituencyVO>> getConstituencies(
            @PathVariable Long stateId,
            @RequestParam(required = false) String type) {
        return ResponseEntity.ok(
                geographyService.getConstituencies(stateId, type));
    }

    @PostMapping("/constituencies")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ConstituencyVO> createConstituency(
            @RequestBody ConstituencyVO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(geographyService.createConstituency(request));
    }

    // ---------------- ASSEMBLY - VILLAGE MAPPING ----------------

    @PostMapping("/assembly-constituencies/{constituencyId}/villages/{villageId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> mapVillageToAssembly(
            @PathVariable Long constituencyId,
            @PathVariable Long villageId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                geographyService.mapVillageToAssembly(constituencyId, villageId));
    }

    @GetMapping("/assembly-constituencies/{constituencyId}/villages")
    public ResponseEntity<List<Map<String, Object>>> getAssemblyVillages(
            @PathVariable Long constituencyId) {
        return ResponseEntity.ok(
                geographyService.getAssemblyVillages(constituencyId));
    }

    // ---------------- ASSEMBLY - WARD MAPPING ----------------

    @PostMapping("/assembly-constituencies/{constituencyId}/wards/{wardId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> mapWardToAssembly(
            @PathVariable Long constituencyId,
            @PathVariable Long wardId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                geographyService.mapWardToAssembly(constituencyId, wardId));
    }

    @GetMapping("/assembly-constituencies/{constituencyId}/wards")
    public ResponseEntity<List<Map<String, Object>>> getAssemblyWards(
            @PathVariable Long constituencyId) {
        return ResponseEntity.ok(
                geographyService.getAssemblyWards(constituencyId));
    }

    // ---------------- PARLIAMENTARY - ASSEMBLY MAPPING ----------------

    @PostMapping(
        "/parliamentary-constituencies/{parliamentaryId}/assembly-constituencies/{assemblyId}"
    )
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> mapAssemblyToParliamentary(
            @PathVariable Long parliamentaryId,
            @PathVariable Long assemblyId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                geographyService.mapAssemblyToParliamentary(
                        parliamentaryId, assemblyId));
    }

    @GetMapping(
        "/parliamentary-constituencies/{parliamentaryId}/assembly-constituencies"
    )
    public ResponseEntity<List<Map<String, Object>>> getParliamentaryAssemblies(
            @PathVariable Long parliamentaryId) {
        return ResponseEntity.ok(
                geographyService.getParliamentaryAssemblies(parliamentaryId));
    }
}
