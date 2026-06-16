package com.example.backend.controller;

import com.example.backend.dto.CohortMemberResponse;
import com.example.backend.service.CohortMembershipService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cohort-groups")
public class CohortMembershipController {

    private final CohortMembershipService cohortMembershipService;

    public CohortMembershipController(
            CohortMembershipService cohortMembershipService
    ) {
        this.cohortMembershipService = cohortMembershipService;
    }

    @PostMapping("/{groupId}/join")
    @ResponseStatus(HttpStatus.CREATED)
    public CohortMemberResponse joinGroup(
            Authentication authentication,
            @PathVariable Long groupId
    ) {
        return cohortMembershipService.joinGroup(
                authentication.getName(),
                groupId
        );
    }

    @DeleteMapping("/{groupId}/leave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveGroup(
            Authentication authentication,
            @PathVariable Long groupId
    ) {
        cohortMembershipService.leaveGroup(
                authentication.getName(),
                groupId
        );
    }


    @GetMapping("/{groupId}/members")
    public List<CohortMemberResponse> getGroupMembers(
            Authentication authentication,
            @PathVariable Long groupId
    ) {
        return cohortMembershipService.getGroupMembers(
                authentication.getName(),
                groupId
        );
    }
}