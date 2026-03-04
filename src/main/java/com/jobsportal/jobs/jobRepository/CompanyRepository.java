package com.jobsportal.jobs.jobRepository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jobsportal.jobs.JobsModel.Company;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    public Optional<Company> findBycompanyName(String companyName);

}
