package com.example.backend.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.List;

@Data
public class UpdateTutorProfileRequest {

    private List<Long> courseIds;

    @Min(value = 0, message = "Hourly rate cannot be negative")
    private Integer hourlyRate;

    private String description;

    private String availability;

    private Boolean online;

    private Boolean active;
}
