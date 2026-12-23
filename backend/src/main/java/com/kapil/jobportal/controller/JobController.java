package com.kapil.jobportal.controller;

import com.kapil.jobportal.dto.JobResponse;
import com.kapil.jobportal.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

/** Public endpoints: anyone can search and view jobs. */
@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping
    public Page<JobResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer minSalary,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return jobService.search(keyword, skill, location, minSalary, pageable);
    }

    @GetMapping("/{id}")
    public JobResponse getOne(@PathVariable Long id) {
        return jobService.getOne(id);
    }
}
