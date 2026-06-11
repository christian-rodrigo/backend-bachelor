package com.example.backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TutorSearchFilter {

    private Long courseId;
    private Boolean online;
    private Integer maxHourlyRate;
    private String keyword;

}
