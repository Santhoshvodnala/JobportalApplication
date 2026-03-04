package com.jobsportal.jobs.jobRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jobsportal.jobs.JobsModel.CompanyRecruiter;

@Repository
public interface CompanyRecruiterRepository extends JpaRepository<CompanyRecruiter, Long> {

    public CompanyRecruiter findByRecruiterId(Long recruiterId);

}
