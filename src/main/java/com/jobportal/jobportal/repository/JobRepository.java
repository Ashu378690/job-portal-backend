package com.jobportal.jobportal.repository;

import com.jobportal.jobportal.entity.Job;
import com.jobportal.jobportal.entity.JobType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByCompanyId(Long companyId);

    @Query("""
            SELECT j FROM Job j
            WHERE (:keyword IS NULL
                   OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(j.skillsRequired) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:location IS NULL
                   OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
              AND (:jobType IS NULL OR j.jobType = :jobType)
              AND (:minSalary IS NULL OR j.salaryMax >= :minSalary)
            """)
    Page<Job> search(@Param("keyword") String keyword,
                     @Param("location") String location,
                     @Param("jobType") JobType jobType,
                     @Param("minSalary") Double minSalary,
                     Pageable pageable);
}
