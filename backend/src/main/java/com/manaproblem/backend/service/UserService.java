
package com.manaproblem.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.manaproblem.backend.bo.DepartmentBO;
import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.DepartmentRepository;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.security.JwtService;
import com.manaproblem.backend.vo.UserVO;
import java.util.*;

@Service
public class UserService extends BaseService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private DepartmentRepository departmentRepository;


    // 1. REGISTER USER
    public UserVO registerUser(UserVO vo) {

        if (userRepository.existsByEmail(vo.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        UserBO bo = new UserBO();
        UserVO userVO = new UserVO();

        copyProperties(
            vo,
            bo,
            "id",
            "role",
            "createdAt"
        );

        bo.setPassword(passwordEncoder.encode(vo.getPassword()));
        bo.setRole("CITIZEN");

        UserBO savedBO = userRepository.save(bo);
        copyProperties(savedBO, userVO);
        userVO.setDepartmentId(savedBO.getDepartmentId());
        userVO.setPassword(null);

        return userVO;
    }



    public UserVO loginUser(UserVO vo) {

        UserBO bo = userRepository.findByEmail(vo.getEmail())
                .orElseThrow(() ->
                    new RuntimeException("Invalid email or password")
                );

        // Verify password
        if (!passwordEncoder.matches(
                vo.getPassword(),
                bo.getPassword())) {

            throw new RuntimeException("Invalid email or password");
        }

        UserVO userVO = new UserVO();

        copyProperties(bo, userVO);
        userVO.setDepartmentId(bo.getDepartmentId());
        // Never return password
        userVO.setPassword(null);

        // Generate JWT token
        String token = jwtService.generateToken(
                bo.getEmail(),
                bo.getRole()
        );

        userVO.setToken(token);

        return userVO;
    }


    
public UserVO createAdmin(UserVO vo) {

    if (vo.getFullName() == null || vo.getFullName().isBlank()) {
        throw new IllegalArgumentException("Full name is required.");
    }

    if (vo.getEmail() == null || vo.getEmail().isBlank()) {
        throw new IllegalArgumentException("Email is required.");
    }

    if (vo.getPassword() == null || vo.getPassword().length() < 8) {
        throw new IllegalArgumentException(
                "Password must contain at least 8 characters.");
    }

    if (vo.getDepartmentId() == null) {
        throw new IllegalArgumentException("Please assign a department.");
    }

    if (userRepository.existsByEmail(vo.getEmail().trim())) {
        throw new IllegalArgumentException("Email already exists.");
    }

    DepartmentBO department = departmentRepository
            .findById(vo.getDepartmentId())
            .orElseThrow(() ->
                    new IllegalArgumentException("Department not found."));

    if (!department.isActive()) {
        throw new IllegalArgumentException("Selected department is inactive.");
    }

    UserBO admin = new UserBO();
    admin.setFullName(vo.getFullName().trim());
    admin.setEmail(vo.getEmail().trim());
    admin.setPassword(passwordEncoder.encode(vo.getPassword()));
    admin.setRole("ADMIN");
    admin.setDepartmentId(department.getId());

    UserBO savedAdmin = userRepository.save(admin);

    UserVO response = new UserVO();
    response.setId(savedAdmin.getId());
    response.setFullName(savedAdmin.getFullName());
    response.setEmail(savedAdmin.getEmail());
    response.setRole(savedAdmin.getRole());
    response.setDepartmentId(savedAdmin.getDepartmentId());
    response.setDepartmentName(department.getDepartmentName());
    response.setCreatedAt(savedAdmin.getCreatedAt());
    response.setPassword(null);
    response.setToken(null);

    return response;
}


public List<UserVO> getAllAdmins() {

    List<UserBO> adminList = userRepository.findByRole("ADMIN");

    return adminList.stream().map(admin -> {

        UserVO response = new UserVO();

        response.setId(admin.getId());
        response.setFullName(admin.getFullName());
        response.setEmail(admin.getEmail());
        response.setRole(admin.getRole());
        response.setDepartmentId(admin.getDepartmentId());
        response.setCreatedAt(admin.getCreatedAt());

        if (admin.getDepartmentId() != null) {
            departmentRepository.findById(admin.getDepartmentId())
                    .ifPresent(department ->
                            response.setDepartmentName(
                                    department.getDepartmentName()));
        }

        response.setPassword(null);
        response.setToken(null);

        return response;

    }).toList();
}


public UserVO updateAdmin(Long id, UserVO vo) {

    UserBO admin = userRepository.findByIdAndRole(id, "ADMIN")
            .orElseThrow(() ->
                    new IllegalArgumentException("Admin not found."));

    if (vo.getFullName() == null || vo.getFullName().isBlank()) {
        throw new IllegalArgumentException("Full name is required.");
    }

    if (vo.getEmail() == null || vo.getEmail().isBlank()) {
        throw new IllegalArgumentException("Email is required.");
    }

    if (vo.getDepartmentId() == null) {
        throw new IllegalArgumentException("Please select a department.");
    }

    String email = vo.getEmail().trim();

    userRepository.findByEmail(email).ifPresent(existingUser -> {
        if (!existingUser.getId().equals(id)) {
            throw new IllegalArgumentException("Email already exists.");
        }
    });

    DepartmentBO department = departmentRepository
            .findById(vo.getDepartmentId())
            .orElseThrow(() ->
                    new IllegalArgumentException("Department not found."));

    if (!department.isActive()) {
        throw new IllegalArgumentException("Selected department is inactive.");
    }

    admin.setFullName(vo.getFullName().trim());
    admin.setEmail(email);
    admin.setDepartmentId(department.getId());

    UserBO updatedAdmin = userRepository.save(admin);

    UserVO response = new UserVO();
    response.setId(updatedAdmin.getId());
    response.setFullName(updatedAdmin.getFullName());
    response.setEmail(updatedAdmin.getEmail());
    response.setRole(updatedAdmin.getRole());
    response.setDepartmentId(updatedAdmin.getDepartmentId());
    response.setDepartmentName(department.getDepartmentName());
    response.setCreatedAt(updatedAdmin.getCreatedAt());
    response.setPassword(null);
    response.setToken(null);

    return response;
}


    
}
