package com.kapil.jobportal.specification;

import com.kapil.jobportal.model.Job;
import com.kapil.jobportal.model.JobStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class JobSpecs {

    private JobSpecs() {}

    /** Every filter is optional. Only OPEN jobs are returned. */
    public static Specification<Job> search(String keyword, String skill, String location, Integer minSalary) {
        return (root, query, cb) -> {
            query.distinct(true);
            List<Predicate> p = new ArrayList<>();
            p.add(cb.equal(root.get("status"), JobStatus.OPEN));

            if (keyword != null && !keyword.isBlank()) {
                p.add(cb.like(cb.lower(root.get("title")), "%" + keyword.trim().toLowerCase() + "%"));
            }
            if (location != null && !location.isBlank()) {
                p.add(cb.like(cb.lower(root.get("location")), "%" + location.trim().toLowerCase() + "%"));
            }
            if (skill != null && !skill.isBlank()) {
                Join<Job, String> s = root.join("skills");
                p.add(cb.equal(cb.lower(s), skill.trim().toLowerCase()));
            }
            if (minSalary != null) {
                // show jobs whose maximum salary reaches the requested minimum
                p.add(cb.greaterThanOrEqualTo(root.get("maxSalary"), minSalary));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
    }
}
