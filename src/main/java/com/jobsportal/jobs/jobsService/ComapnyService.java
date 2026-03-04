package com.jobsportal.jobs.jobsService;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jobsportal.jobs.jobRepository.CompanyRecruiterRepository;
import com.jobsportal.jobs.jobRepository.CompanyRepository;

@Service
public class ComapnyService {

    @Autowired
    CompanyRepository companyRepository;

    @Autowired
    CompanyRecruiterRepository companyRecruiterRepository;

    public String createCompany(CompanyRequest companyReq, Long recruiterId, String recrutierEmail)
            throws JobNotFoundException {

        Company company = new Company();
        company.setCompanyName(companyReq.companyName());
        company.setIndustry(companyReq.industry());
        company.setLocation(companyReq.location());
        // company.setStatus(CompanyStatus.valueOf(companyReq.status()));

        CompanyRecruiter companyRecruiter = new CompanyRecruiter();
        companyRecruiter.setCompanyId(company.getCompanyId());
        companyRecruiter.setRecruiterId(recruiterId);
        companyRecruiter.setRecruiterEmail(recrutierEmail);

        companyRecruiterRepository.save(companyRecruiter);

        return "Company Created Successfully";

    }

    public CompanyStatusResponse getCompanyStatus(Long recruiterId) {
        CompanyRecruiter company = companyRecruiterRepository.findByRecruiterId(recruiterId);

        return new CompanyStatusResponse(company != null, company != null ? company.getCompanyId() : null,
                company != null ? company.getCompanyId() : null);
    }

}
