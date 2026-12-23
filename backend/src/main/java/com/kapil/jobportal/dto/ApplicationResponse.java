package com.kapil.jobportal.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ApplicationResponse(
        Long id, Long jobId, String jobTitle, String company,
        String status, LocalDateTime appliedAt, List<HistoryItem> history) {}
