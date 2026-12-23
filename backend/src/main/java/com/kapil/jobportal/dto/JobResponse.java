package com.kapil.jobportal.dto;

import com.kapil.jobportal.model.Job;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.TreeSet;

public record JobResponse(
        Long id, String title, String description, String company, String location,
        Integer minSalary, Integer maxSalary, Set<String> skills,
        String status, LocalDateTime createdAt) {

    public static JobResponse from(Job j) {
        return new JobResponse(j.getId(), j.getTitle(), j.getDescription(), j.getCompany(),
                j.getLocation(), j.getMinSalary(), j.getMaxSalary(),
                new TreeSet<>(j.getSkills()), j.getStatus().name(), j.getCreatedAt());
    }
}
