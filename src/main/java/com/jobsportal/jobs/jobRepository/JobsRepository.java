package com.jobsportal.jobs.jobRepository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jobsportal.jobs.JobsModel.Jobs;

public interface JobsRepository extends JpaRepository<Jobs, Long> {

}
