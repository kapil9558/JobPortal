package com.kapil.jobportal.service;

import com.kapil.jobportal.dto.JobRequest;
import com.kapil.jobportal.dto.JobResponse;
import com.kapil.jobportal.exception.ApiException;
import com.kapil.jobportal.model.Job;
import com.kapil.jobportal.model.JobStatus;
import com.kapil.jobportal.model.User;
import com.kapil.jobportal.repository.JobRepository;
import com.kapil.jobportal.repository.UserRepository;
import com.kapil.jobportal.specification.JobSpecs;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepo;
    private final UserRepository userRepo;

    @Transactional
    public JobResponse create(JobRequest req, String recruiterEmail) {
        User recruiter = userRepo.findByEmail(recruiterEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        Job job = new Job();
        job.setRecruiter(recruiter);
        applyRequest(job, req);
        return JobResponse.from(jobRepo.save(job));
    }

    @Transactional
    public JobResponse update(Long id, JobRequest req, String recruiterEmail) {
        Job job = ownedJob(id, recruiterEmail);
        applyRequest(job, req);
        return JobResponse.from(job);
    }

    @Transactional
    public JobResponse close(Long id, String recruiterEmail) {
        Job job = ownedJob(id, recruiterEmail);
        job.setStatus(JobStatus.CLOSED);
        return JobResponse.from(job);
    }

    @Transactional(readOnly = true)
    public List<JobResponse> myJobs(String recruiterEmail) {
        return jobRepo.findByRecruiterEmailOrderByCreatedAtDesc(recruiterEmail)
                .stream().map(JobResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> search(String keyword, String skill, String location,
                                    Integer minSalary, Pageable pageable) {
        return jobRepo.findAll(JobSpecs.search(keyword, skill, location, minSalary), pageable)
                .map(JobResponse::from);
    }

    @Transactional(readOnly = true)
    public JobResponse getOne(Long id) {
        Job job = jobRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job not found"));
        return JobResponse.from(job);
    }

    // ---------- helpers ----------

    /** Loads the job and makes sure it belongs to the logged-in recruiter. */
    private Job ownedJob(Long id, String recruiterEmail) {
        Job job = jobRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job not found"));
        if (!job.getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only modify your own jobs");
        }
        return job;
    }

    private void applyRequest(Job job, JobRequest req) {
        if (req.minSalary() > req.maxSalary()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "minSalary cannot be greater than maxSalary");
        }
        Set<String> skills = req.skills().stream()
                .map(s -> s.trim().toLowerCase())
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
        if (skills.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "At least one skill is required");
        }
        job.setTitle(req.title().trim());
        job.setDescription(req.description().trim());
        job.setCompany(req.company().trim());
        job.setLocation(req.location().trim());
        job.setMinSalary(req.minSalary());
        job.setMaxSalary(req.maxSalary());
        job.getSkills().clear();
        job.getSkills().addAll(skills);
    }
}
