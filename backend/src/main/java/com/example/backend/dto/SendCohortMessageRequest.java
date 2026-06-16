package com.example.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SendCohortMessageRequest {

    @NotBlank(message = "Message content is required")
    @Size(
            max = 2000,
            message = "Message cannot contain more than 2000 characters"
    )
    private String content;
}