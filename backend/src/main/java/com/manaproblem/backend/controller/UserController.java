
package com.manaproblem.backend.controller;

import com.manaproblem.backend.service.UserService;
import com.manaproblem.backend.vo.UserVO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public UserVO registerUser(@RequestBody UserVO vo) {
        return userService.registerUser(vo);
    }

    @PostMapping("/login")
    public UserVO loginUser(@RequestBody UserVO vo) {
        return userService.loginUser(vo);
    }

    @PostMapping("/admin")
    public ResponseEntity<?> createAdmin(@RequestBody UserVO vo) {
        try {
            return ResponseEntity.ok(userService.createAdmin(vo));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/admin")
    public List<UserVO> getAllAdmins() {
        return userService.getAllAdmins();
    }

    @PutMapping("/admin/{id}")
    public ResponseEntity<?> updateAdmin(
            @PathVariable Long id,
            @RequestBody UserVO vo) {
        try {
            return ResponseEntity.ok(userService.updateAdmin(id, vo));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
