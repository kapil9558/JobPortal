package com.kapil.jobportal.controller;

import com.kapil.jobportal.dto.ApplicantResponse;
import com.kapil.jobportal.dto.JobRequest;
import com.kapil.jobportal.dto.JobResponse;
import com.kapil.jobportal.dto.StatusUpdateRequest;
import com.kapil.jobportal.service.ApplicationService;
import com.kapil.jobportal.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recruiter")
@RequiredArgsConstructor
public class RecruiterController {

    private final JobService jobService;
    private final ApplicationService applicationService;

    @PostMapping("/jobs")
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody JobRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.create(req, auth.getName()));
    }

    @GetMapping("/jobs")
    public List<JobResponse> myJobs(Authentication auth) {
        return jobService.myJobs(auth.getName());
    }

    @PutMapping("/jobs/{id}")
    public JobResponse updateJob(@PathVariable Long id, @Valid @RequestBody JobRequest req, Authentication auth) {
        return jobService.update(id, req, auth.getName());
    }

    @PatchMapping("/jobs/{id}/close")
    public JobResponse closeJob(@PathVariable Long id, Authentication auth) {
        return jobService.close(id, auth.getName());
    }

    @GetMapping("/jobs/{jobId}/applications")
    public List<ApplicantResponse> applicants(@PathVariable Long jobId, Authentication auth) {
        return applicationService.applicants(jobId, auth.getName());
    }

    @PatchMapping("/applications/{id}/status")
    public Map<String, String> updateStatus(@PathVariable Long id,
                                            @Valid @RequestBody StatusUpdateRequest req,
                                            Authentication auth) {
        String newStatus = applicationService.updateStatus(id, req.status(), auth.getName());
        return Map.of("status", newStatus);
    }

    @GetMapping("/applications/{id}/resume")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id, Authentication auth)
            throws MalformedURLException {
        Path path = applicationService.resumePathForRecruiter(id, auth.getName());
        Resource resource = new UrlResource(path.toUri());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"resume-" + id + ".pdf\"")
                .body(resource);
    }
}
