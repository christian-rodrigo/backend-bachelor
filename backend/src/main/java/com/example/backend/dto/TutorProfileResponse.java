package com.example.backend.dto;

import lombok.Data;

import java.util.List;

@Data
public class TutorProfileResponse {
    private Long id;
    private Long userId;
    private String tutorName;
    private List<String> courses;
    private String description;
    private Integer hourlyRate;
    private String availability;
    private boolean online;
    private boolean active;
}
