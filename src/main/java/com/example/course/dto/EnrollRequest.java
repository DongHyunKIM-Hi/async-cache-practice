package com.example.course.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EnrollRequest(@NotBlank @Email String email) {
}
