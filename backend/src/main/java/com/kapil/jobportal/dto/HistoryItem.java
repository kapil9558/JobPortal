package com.kapil.jobportal.dto;

import java.time.LocalDateTime;

public record HistoryItem(String fromStatus, String toStatus, LocalDateTime changedAt) {}
