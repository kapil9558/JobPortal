package com.kapil.jobportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record JobRequest(
        @NotBlank String title,
        @NotBlank @Size(max = 4000) String description,
        @NotBlank String company,
        @NotBlank String location,
        @NotNull @Positive Integer minSalary,
        @NotNull @Positive Integer maxSalary,
        @NotEmpty Set<String> skills) {}
