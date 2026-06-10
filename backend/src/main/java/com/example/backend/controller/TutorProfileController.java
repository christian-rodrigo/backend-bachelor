package com.example.backend.controller;

import com.example.backend.dto.CreateTutorProfileRequest;
import com.example.backend.dto.TutorProfileResponse;
import com.example.backend.dto.UpdateTutorProfileRequest;
import com.example.backend.service.TutorProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tutors")
public class TutorProfileController {

    private final TutorProfileService tutorProfileService;

    public TutorProfileController(TutorProfileService tutorProfileService) {
        this.tutorProfileService = tutorProfileService;
    }

    @PostMapping("/me")
    @ResponseStatus(HttpStatus.CREATED)
    public TutorProfileResponse becomeTutor(
            Authentication authentication,
            @Valid @RequestBody CreateTutorProfileRequest request
    ){
        String email = authentication.getName();
        return tutorProfileService.createTutorProfile(email, request);
    }

    @GetMapping("/me")
    public TutorProfileResponse getMyTutorProfile(Authentication authentication){
        String email = authentication.getName();
        return tutorProfileService.getTutorProfile(email);
    }

    @PatchMapping("/me")
    public TutorProfileResponse updateMyTutorProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateTutorProfileRequest request
    ){
        String email = authentication.getName();
        return tutorProfileService.updateTutorProfile(email, request);
    }

    @GetMapping
    public List<TutorProfileResponse> getAllActiveTutors(){
        return tutorProfileService.getAllActiveTutors();
    }

    @GetMapping("/{id}")
    public TutorProfileResponse getTutorById(@PathVariable Long id){
        return tutorProfileService.getTutorById(id);
    }

}

