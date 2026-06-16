package com.example.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CohortMemberResponse {

    private Long userId;

    private String name;

    private String avatarSeed;

    private String degreeProgram;

    private Integer semester;

    private LocalDateTime joinedAt;
}