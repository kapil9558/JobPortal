package com.kapil.jobportal.repository;

import com.kapil.jobportal.model.Application;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByJobIdAndCandidateId(Long jobId, Long candidateId);

    // EntityGraph loads the job in the same query (avoids the N+1 problem)
    @EntityGraph(attributePaths = "job")
    List<Application> findByCandidateEmailOrderByAppliedAtDesc(String email);

    @EntityGraph(attributePaths = "candidate")
    List<Application> findByJobIdOrderByAppliedAtDesc(Long jobId);
}
