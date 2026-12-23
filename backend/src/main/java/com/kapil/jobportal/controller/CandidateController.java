package com.kapil.jobportal.controller;

import com.kapil.jobportal.dto.ApplicationResponse;
import com.kapil.jobportal.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/candidate")
@RequiredArgsConstructor
public class CandidateController {

    private final ApplicationService applicationService;

    @PostMapping(value = "/jobs/{jobId}/apply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApplicationResponse> apply(
            @PathVariable Long jobId,
            @RequestParam("resume") MultipartFile resume,
            @RequestParam(value = "coverNote", required = false) String coverNote,
            Authentication auth) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.apply(jobId, resume, coverNote, auth.getName()));
    }

    @GetMapping("/applications")
    public List<ApplicationResponse> myApplications(Authentication auth) {
        return applicationService.myApplications(auth.getName());
    }
}
