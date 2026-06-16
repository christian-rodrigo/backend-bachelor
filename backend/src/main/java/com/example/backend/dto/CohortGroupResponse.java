package com.example.backend.dto;

import com.example.backend.enums.SemesterTerm;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CohortGroupResponse {

    private Long id;

    private Long universityId;
    private String universityName;

    private String degreeProgram;

    private SemesterTerm semesterTerm;
    private Integer startYear;

    private String displayName;

    private String description;

    private boolean active;

    private LocalDateTime createdAt;

    private long memberCount;

    private boolean joined;
}
