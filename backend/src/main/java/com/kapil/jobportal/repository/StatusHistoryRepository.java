package com.kapil.jobportal.repository;

import com.kapil.jobportal.model.ApplicationStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StatusHistoryRepository extends JpaRepository<ApplicationStatusHistory, Long> {

    @Query("select h from ApplicationStatusHistory h join fetch h.application a " +
           "where a.id in :ids order by h.changedAt asc, h.id asc")
    List<ApplicationStatusHistory> findForApplications(@Param("ids") List<Long> ids);
}
