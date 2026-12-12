
package com.manaproblem.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;
import com.manaproblem.backend.vo.GrievanceMessageVO;

@Service
@Transactional
public class GrievanceMessageService {

    private final GrievanceMessageRepository messageRepository;
    private final GrievanceRepository grievanceRepository;
    private final UserRepository userRepository;

    public GrievanceMessageService(
            GrievanceMessageRepository messageRepository,
            GrievanceRepository grievanceRepository,
            UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.grievanceRepository = grievanceRepository;
        this.userRepository = userRepository;
    }

    public GrievanceMessageVO sendMessage(
            Integer grievanceId, String message, String email) {

        UserBO user = getUser(email);
        GrievanceBO grievance = getGrievance(grievanceId);

        validateAccess(user, grievance);

        if (message == null || message.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Message cannot be empty");
        }

        if (message.trim().length() > 2000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Message cannot exceed 2000 characters");
        }

        GrievanceMessageBO entity = new GrievanceMessageBO();
        entity.setGrievance(grievance);
        entity.setSender(user);
        entity.setMessage(message.trim());

        return convertToVO(messageRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<GrievanceMessageVO> getMessages(
            Integer grievanceId, String email) {

        UserBO user = getUser(email);
        GrievanceBO grievance = getGrievance(grievanceId);

        validateAccess(user, grievance);

        return messageRepository
                .findByGrievance_IdOrderByCreatedAtAsc(grievanceId)
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    private UserBO getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private GrievanceBO getGrievance(Integer id) {
        return grievanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Grievance not found"));
    }

    private void validateAccess(UserBO user, GrievanceBO grievance) {

        String role = user.getRole();

        boolean isAdmin = "ADMIN".equalsIgnoreCase(role);

        boolean isOwner = grievance.getUser() != null
                && grievance.getUser().getId().equals(user.getId());

        if (!isAdmin && !isOwner) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot access this grievance conversation");
        }
    }

    private GrievanceMessageVO convertToVO(GrievanceMessageBO entity) {

        GrievanceMessageVO vo = new GrievanceMessageVO();

        vo.setId(entity.getId());
        vo.setGrievanceId(entity.getGrievance().getId());
        vo.setSenderName(entity.getSender().getFullName());
        vo.setSenderRole(entity.getSender().getRole());
        vo.setMessage(entity.getMessage());
        vo.setCreatedAt(entity.getCreatedAt());

        return vo;
    }
}
