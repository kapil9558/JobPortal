package com.kapil.jobportal.service;

import com.kapil.jobportal.dto.ApplicantResponse;
import com.kapil.jobportal.dto.ApplicationResponse;
import com.kapil.jobportal.dto.HistoryItem;
import com.kapil.jobportal.exception.ApiException;
import com.kapil.jobportal.model.*;
import com.kapil.jobportal.repository.ApplicationRepository;
import com.kapil.jobportal.repository.JobRepository;
import com.kapil.jobportal.repository.StatusHistoryRepository;
import com.kapil.jobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository appRepo;
    private final StatusHistoryRepository historyRepo;
    private final JobRepository jobRepo;
    private final UserRepository userRepo;
    private final FileStorageService fileStorage;

    // ================= CANDIDATE =================

    @Transactional
    public ApplicationResponse apply(Long jobId, MultipartFile resume, String coverNote, String email)
            throws IOException {

        Job job = jobRepo.findById(jobId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job not found"));
        if (job.getStatus() != JobStatus.OPEN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This job is closed");
        }
        User candidate = userRepo.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (appRepo.existsByJobIdAndCandidateId(jobId, candidate.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "You already applied to this job");
        }
        if (coverNote != null && coverNote.length() > 1000) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cover note is too long (max 1000 characters)");
        }

        String stored = fileStorage.saveResume(resume);

        Application a = new Application();
        a.setJob(job);
        a.setCandidate(candidate);
        a.setCoverNote(coverNote);
        a.setResumePath(stored);
        try {
            appRepo.saveAndFlush(a);
        } catch (DataIntegrityViolationException e) {   // two clicks at the same time
            fileStorage.delete(stored);
            throw new ApiException(HttpStatus.CONFLICT, "You already applied to this job");
        }
        saveHistory(a, null, ApplicationStatus.APPLIED);

        return new ApplicationResponse(a.getId(), job.getId(), job.getTitle(), job.getCompany(),
                a.getStatus().name(), a.getAppliedAt(),
                List.of(new HistoryItem(null, ApplicationStatus.APPLIED.name(), a.getAppliedAt())));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> myApplications(String email) {
        List<Application> apps = appRepo.findByCandidateEmailOrderByAppliedAtDesc(email);
        if (apps.isEmpty()) return List.of();

        List<Long> ids = apps.stream().map(Application::getId).toList();
        // one query for all histories (instead of one query per application)
        Map<Long, List<HistoryItem>> historyByApp = historyRepo.findForApplications(ids).stream()
                .collect(Collectors.groupingBy(
                        h -> h.getApplication().getId(),
                        Collectors.mapping(h -> new HistoryItem(
                                h.getFromStatus() == null ? null : h.getFromStatus().name(),
                                h.getToStatus().name(),
                                h.getChangedAt()), Collectors.toList())));

        return apps.stream().map(a -> new ApplicationResponse(
                a.getId(), a.getJob().getId(), a.getJob().getTitle(), a.getJob().getCompany(),
                a.getStatus().name(), a.getAppliedAt(),
                historyByApp.getOrDefault(a.getId(), List.of()))).toList();
    }

    // ================= RECRUITER =================

    @Transactional(readOnly = true)
    public List<ApplicantResponse> applicants(Long jobId, String recruiterEmail) {
        Job job = jobRepo.findById(jobId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job not found"));
        if (!job.getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not your job");
        }
        return appRepo.findByJobIdOrderByAppliedAtDesc(jobId).stream()
                .map(a -> new ApplicantResponse(a.getId(), a.getCandidate().getName(),
                        a.getCandidate().getEmail(), a.getStatus().name(),
                        a.getCoverNote(), a.getAppliedAt()))
                .toList();
    }

    @Transactional
    public String updateStatus(Long appId, ApplicationStatus next, String recruiterEmail) {
        Application a = ownedApplication(appId, recruiterEmail);
        ApplicationStatus old = a.getStatus();
        if (!old.canMoveTo(next)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Cannot move from " + old + " to " + next);
        }
        a.setStatus(next);
        saveHistory(a, old, next);
        return next.name();
    }

    @Transactional(readOnly = true)
    public Path resumePathForRecruiter(Long appId, String recruiterEmail) {
        Application a = ownedApplication(appId, recruiterEmail);
        Path p = fileStorage.load(a.getResumePath());
        if (!Files.exists(p)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Resume file not found");
        }
        return p;
    }

    // ================= helpers =================

    private Application ownedApplication(Long appId, String recruiterEmail) {
        Application a = appRepo.findById(appId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Application not found"));
        if (!a.getJob().getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not your job");
        }
        return a;
    }

    private void saveHistory(Application a, ApplicationStatus from, ApplicationStatus to) {
        ApplicationStatusHistory h = new ApplicationStatusHistory();
        h.setApplication(a);
        h.setFromStatus(from);
        h.setToStatus(to);
        historyRepo.save(h);
    }
}
