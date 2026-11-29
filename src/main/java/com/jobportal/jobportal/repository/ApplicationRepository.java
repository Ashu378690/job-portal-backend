package com.jobportal.jobportal.repository;

import com.jobportal.jobportal.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByJobIdAndCandidateId(Long jobId, Long candidateId);

    List<Application> findByCandidateId(Long candidateId);

    List<Application> findByJobId(Long jobId);
}
