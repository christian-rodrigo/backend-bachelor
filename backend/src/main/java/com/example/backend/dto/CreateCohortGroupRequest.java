package com.example.backend.dto;

import com.example.backend.enums.SemesterTerm;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateCohortGroupRequest {


    @NotNull(message = "University is required")
    private Long universityId;

    @NotBlank(message = "Degree program is required")
    @Size(
            max = 150,
            message = "Degree program cannot contain more than 150 characters"
    )
    private String degreeProgram;


    @NotNull(message = "Semester term is required")
    private SemesterTerm semesterTerm;

    @NotNull(message = "Starting year is required")
    @Positive(message = "Starting year must be positive")
    private Integer startYear;

    @Size(
            max = 1000,
            message = "Description cannot contain more than 1000 characters"
    )
    private String description;
}