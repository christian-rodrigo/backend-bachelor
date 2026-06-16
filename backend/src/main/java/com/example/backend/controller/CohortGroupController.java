package com.example.backend.controller;

import com.example.backend.dto.CohortGroupResponse;
import com.example.backend.dto.CreateCohortGroupRequest;
import com.example.backend.service.CohortGroupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cohort-groups")
public class CohortGroupController {

    private final CohortGroupService cohortGroupService;

    public CohortGroupController(CohortGroupService cohortGroupService) {
        this.cohortGroupService = cohortGroupService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CohortGroupResponse createGroup(
            Authentication authentication,
            @Valid @RequestBody CreateCohortGroupRequest request) {

        return cohortGroupService.createGroup(authentication.getName(), request);
    }

    @GetMapping
    public List<CohortGroupResponse> getAllGroups(
            Authentication authentication
    ){
        return cohortGroupService.getAllActiveGroups(authentication.getName());
    }

    @GetMapping("/recommended")
    public List<CohortGroupResponse> getRecommendedGroups(
            Authentication authentication
    ) {
        return cohortGroupService.getRecommendedGroups(
                authentication.getName()
        );
    }

    @GetMapping("/{groupId}")
    public CohortGroupResponse getGroupById(
            Authentication authentication,
            @PathVariable Long groupId
    ) {
        return cohortGroupService.getGroupById(
                groupId,
                authentication.getName()
        );
    }

}
