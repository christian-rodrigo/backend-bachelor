package com.example.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CohortMessageResponse {

    private Long id;


    private Long cohortGroupId;


    private Long senderId;
    private String senderName;
    private String senderAvatarSeed;


    private String content;

    private LocalDateTime createdAt;
}