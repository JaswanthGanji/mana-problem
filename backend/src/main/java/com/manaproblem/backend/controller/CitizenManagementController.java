
package com.manaproblem.backend.controller;

import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users/citizens")
public class CitizenManagementController {

    private final UserRepository userRepository;

    public CitizenManagementController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Map<String, Object>> getAllCitizens() {

        List<UserBO> citizens = userRepository.findByRole("CITIZEN");

        return citizens.stream().map(user -> {
            Map<String, Object> citizen = new java.util.HashMap<>();

            citizen.put("id", user.getId());
            citizen.put("fullName", user.getFullName());
            citizen.put("email", user.getEmail());
            citizen.put("role", user.getRole());
            citizen.put("createdAt", user.getCreatedAt());

            return citizen;
        }).toList();
    }
}
