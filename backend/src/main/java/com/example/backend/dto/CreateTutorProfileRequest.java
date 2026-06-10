package com.example.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateTutorProfileRequest {

    @NotEmpty(message = "Select at least one course")
    private List<Long> courseIds;

    @NotBlank(message = "Description is required")
    private String description;

    @Min(value = 0, message = "Hourly rate cannot be negative")
    private Integer hourlyRate;

    @NotBlank(message = "Availability is required")
    private String availability;

    private boolean online;
}
