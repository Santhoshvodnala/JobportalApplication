package com.jobsportal.jobs.jobsService;

import com.jobsportal.jobs.dto.CompanyRequest;
import com.jobsportal.jobs.dto.CompanyStatusResponse;
import com.jobsportal.jobs.dto.JobPostRequest;
import com.jobsportal.jobs.dto.JobResponse;

public interface JobsInterface {

    public JobResponse postJobs(JobPostRequest jobPostRequest) throws JobNotFoundException;

    public JobResponse viewJobs();
}
