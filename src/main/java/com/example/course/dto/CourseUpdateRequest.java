package com.example.course.dto;

import jakarta.validation.constraints.NotBlank;

public record CourseUpdateRequest(@NotBlank String title) {
}
