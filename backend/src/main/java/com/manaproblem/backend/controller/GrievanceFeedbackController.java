
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.service.GrievanceFeedbackService;
import com.manaproblem.backend.vo.GrievanceFeedbackVO;

@RestController
@RequestMapping("/api/feedback")
public class GrievanceFeedbackController {

    private final GrievanceFeedbackService feedbackService;
    private final UserRepository userRepository;

    public GrievanceFeedbackController(
            GrievanceFeedbackService feedbackService,
            UserRepository userRepository) {
        this.feedbackService = feedbackService;
        this.userRepository = userRepository;
    }

    @PostMapping("/{grievanceId}")
    public GrievanceFeedbackVO submitFeedback(
            @PathVariable Integer grievanceId,
            @RequestParam Integer rating,
            @RequestParam(required = false) String comments,
            Principal principal) {

        return feedbackService.submitFeedback(
                grievanceId, rating, comments, getEmail(principal));
    }

    @GetMapping("/my")
    public List<GrievanceFeedbackVO> getMyFeedback(Principal principal) {
        return feedbackService.getMyFeedback(getEmail(principal));
    }

    @GetMapping("/admin/all")
    public List<GrievanceFeedbackVO> getAllFeedback(Principal principal) {
        requireAdmin(principal);
        return feedbackService.getAllFeedback();
    }

    @GetMapping("/admin/summary")
    public Object getFeedbackSummary(Principal principal) {
        requireAdmin(principal);

        return java.util.Map.of(
                "averageRating", feedbackService.getAverageRating(),
                "totalFeedback", feedbackService.getTotalFeedbackCount()
        );
    }

    private String getEmail(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Login required");
        }
        return principal.getName();
    }

    private void requireAdmin(Principal principal) {
        UserBO user = userRepository.findByEmail(getEmail(principal))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Admin access required");
        }
    }
}
