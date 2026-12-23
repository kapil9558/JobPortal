package com.kapil.jobportal.dto;

import com.kapil.jobportal.model.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull ApplicationStatus status) {}
