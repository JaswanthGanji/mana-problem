
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.service.GrievanceService;
import com.manaproblem.backend.vo.GrievanceVO;

@RestController
@RequestMapping("/api/grievances")
public class GrievanceController {

    @Autowired
    private GrievanceService grievanceService;

    // FIND ALL GRIEVANCES BASED ON USER ROLE
@GetMapping
public List<GrievanceVO> findAllGrievances(Principal principal) {

    return grievanceService.findAllGrievances(
            principal.getName()
    );
}

@GetMapping("/{id}")
public GrievanceVO findGrievanceById(
        @PathVariable Integer id,
        Principal principal) {

    return grievanceService.findGrievanceById(
            id, principal.getName());
}

@GetMapping("/tracking/{grievanceId}")
public GrievanceVO findByGrievanceId(
        @PathVariable String grievanceId,
        Principal principal) {

    return grievanceService.findByGrievanceId(
            grievanceId, principal.getName());
}

@PutMapping("/{id}")
public GrievanceVO updateGrievance(
        @PathVariable Integer id,
        @RequestBody GrievanceVO vo,
        Principal principal) {

    return grievanceService.updateGrievance(
            id, vo, principal.getName());
}

@PatchMapping("/{id}/status")
public GrievanceVO updateStatus(
        @PathVariable Integer id,
        @RequestParam String status,
        Principal principal) {

    return grievanceService.updateStatus(
            id, status, principal.getName());
}

@DeleteMapping("/{id}")
public String deleteGrievance(
        @PathVariable Integer id,
        Principal principal) {

    return grievanceService.deleteGrievance(
            id, principal.getName());
}

@GetMapping("/count")
public long countGrievances(Principal principal) {

    return grievanceService.countGrievances(
            principal.getName());
}

    // FIND GRIEVANCES BY USER ID
@GetMapping("/user/{userId}")
public List<GrievanceVO> findGrievancesByUserId(
        @PathVariable Long userId,
        Principal principal) {

    return grievanceService.findGrievancesByUserId(
        userId,
        principal.getName()
    );
}


    // CREATE NEW GRIEVANCE
    @PostMapping
    public GrievanceVO createGrievance(
            @RequestBody GrievanceVO vo,
            Principal principal) {

        return grievanceService.createGrievance(
                vo,
                principal.getName()
        );
    }

}
