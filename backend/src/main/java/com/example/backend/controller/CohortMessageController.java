package com.example.backend.controller;

import com.example.backend.dto.CohortMessageResponse;
import com.example.backend.dto.SendCohortMessageRequest;
import com.example.backend.service.CohortMessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CohortMessageController {

    private final CohortMessageService cohortMessageService;

    public CohortMessageController(
            CohortMessageService cohortMessageService
    ) {
        this.cohortMessageService = cohortMessageService;
    }

    @GetMapping("/cohort-groups/{groupId}/messages")
    public List<CohortMessageResponse> getMessages(
            Authentication authentication,
            @PathVariable Long groupId
    ) {
        return cohortMessageService.getMessages(
                authentication.getName(),
                groupId
        );
    }

    @PostMapping("/cohort-groups/{groupId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public CohortMessageResponse sendMessage(
            Authentication authentication,
            @PathVariable Long groupId,
            @Valid @RequestBody SendCohortMessageRequest request
    ) {
        return cohortMessageService.sendMessage(
                authentication.getName(),
                groupId,
                request
        );
    }

    @DeleteMapping("/cohort-messages/{messageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMessage(
            Authentication authentication,
            @PathVariable Long messageId
    ) {
        cohortMessageService.deleteMessage(
                authentication.getName(),
                messageId
        );
    }
}