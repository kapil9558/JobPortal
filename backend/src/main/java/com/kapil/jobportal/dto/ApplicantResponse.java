package com.kapil.jobportal.dto;

import java.time.LocalDateTime;

public record ApplicantResponse(
        Long applicationId, String candidateName, String candidateEmail,
        String status, String coverNote, LocalDateTime appliedAt) {}
