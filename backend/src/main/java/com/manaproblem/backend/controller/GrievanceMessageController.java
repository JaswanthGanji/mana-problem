
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.service.GrievanceMessageService;
import com.manaproblem.backend.vo.GrievanceMessageVO;

@RestController
@RequestMapping("/api/grievances")
public class GrievanceMessageController {

    private final GrievanceMessageService messageService;

    public GrievanceMessageController(
            GrievanceMessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping("/{grievanceId}/messages")
    public GrievanceMessageVO sendMessage(
            @PathVariable Integer grievanceId,
            @RequestBody MessageRequest request,
            Principal principal) {

        return messageService.sendMessage(
                grievanceId,
                request.getMessage(),
                getEmail(principal));
    }

    @GetMapping("/{grievanceId}/messages")
    public List<GrievanceMessageVO> getMessages(
            @PathVariable Integer grievanceId,
            Principal principal) {

        return messageService.getMessages(
                grievanceId, getEmail(principal));
    }

    private String getEmail(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Login required");
        }
        return principal.getName();
    }

    public static class MessageRequest {
        private String message;

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
