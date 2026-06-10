package com.example.backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {

    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must have at least 8 characters")
    private String password;

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "University is required")
    private Long universityId;

    @NotBlank(message = "Degree program is required")
    private String degreeProgram;

}