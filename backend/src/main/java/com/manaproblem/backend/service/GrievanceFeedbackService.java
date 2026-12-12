
package com.manaproblem.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;
import com.manaproblem.backend.vo.GrievanceFeedbackVO;

@Service
@Transactional
public class GrievanceFeedbackService {

    private final GrievanceFeedbackRepository feedbackRepository;
    private final GrievanceRepository grievanceRepository;
    private final UserRepository userRepository;

    public GrievanceFeedbackService(
            GrievanceFeedbackRepository feedbackRepository,
            GrievanceRepository grievanceRepository,
            UserRepository userRepository) {
        this.feedbackRepository = feedbackRepository;
        this.grievanceRepository = grievanceRepository;
        this.userRepository = userRepository;
    }

    public GrievanceFeedbackVO submitFeedback(
            Integer grievanceId,
            Integer rating,
            String comments,
            String email) {

        UserBO citizen = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));

        if (!"CITIZEN".equalsIgnoreCase(citizen.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Citizen access required");
        }

        GrievanceBO grievance = grievanceRepository.findById(grievanceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Grievance not found"));

        if (grievance.getUser() == null ||
                !grievance.getUser().getId().equals(citizen.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot review this grievance");
        }

        if (!"Resolved".equalsIgnoreCase(grievance.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Feedback is allowed only after grievance resolution");
        }

        if (rating == null || rating < 1 || rating > 5) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5");
        }

        if (feedbackRepository.existsByGrievance_Id(grievanceId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Feedback already submitted");
        }

        GrievanceFeedbackBO feedback = new GrievanceFeedbackBO();
        feedback.setGrievance(grievance);
        feedback.setCitizen(citizen);
        feedback.setRating(rating);
        feedback.setComments(comments == null ? null : comments.trim());

        return convertToVO(feedbackRepository.save(feedback));
    }

    @Transactional(readOnly = true)
    public List<GrievanceFeedbackVO> getAllFeedback() {
        return feedbackRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::convertToVO).toList();
    }

    @Transactional(readOnly = true)
    public List<GrievanceFeedbackVO> getMyFeedback(String email) {
        UserBO citizen = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));

        return feedbackRepository
                .findByCitizen_IdOrderByCreatedAtDesc(citizen.getId())
                .stream().map(this::convertToVO).toList();
    }

    @Transactional(readOnly = true)
    public Double getAverageRating() {
        Double average = feedbackRepository.getAverageRating();
        return average == null ? 0.0 : average;
    }

    @Transactional(readOnly = true)
    public Long getTotalFeedbackCount() {
        return feedbackRepository.getTotalFeedbackCount();
    }

    private GrievanceFeedbackVO convertToVO(GrievanceFeedbackBO bo) {
        GrievanceFeedbackVO vo = new GrievanceFeedbackVO();

        vo.setId(bo.getId());
        vo.setGrievanceDatabaseId(bo.getGrievance().getId());
        vo.setGrievanceId(bo.getGrievance().getGrievanceId());
        vo.setCitizenName(bo.getCitizen().getFullName());
        vo.setRating(bo.getRating());
        vo.setComments(bo.getComments());
        vo.setCreatedAt(bo.getCreatedAt());

        return vo;
    }
}
