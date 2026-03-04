
import org.springframework.stereotype.Service;

@Service
public class JobsService implements JobsInterface {

    @Autowired
    JobsRepository jobsRepository;

    @Autowired
    CompanyRepository companyRepository;

    @Override
    public JobResponse postJobs(JobPostRequest jobPostRequest) throws JobNotFoundException {

        Optional<Company> existJob = companyRepository.findById(jobPostRequest.company_id());

        if (existJob.isPresent()) {
            throw new JobNotFoundException("Not a valid Company to post Job");
        }

        Jobs job = new Jobs();
        job.setTitle(jobPostRequest.title());
        job.setDescription(jobPostRequest.description());
        job.setLocation(jobPostRequest.location());
        job.setSkills(jobPostRequest.skills());
        job.setCompany_id(jobPostRequest.company_id());
        job.setExperience(jobPostRequest.experience());
        job.setStatus(Status.valueOf(jobPostRequest.status().toUpperCase()));

        Jobs saved = jobsRepository.save(job);

        return new JobResponse(saved.getTitle(), saved.getDescription(), saved.getSkills(), saved.getLocation(),
                saved.getExperience(), saved.getStatus().toString());
    }

    @Override
    public JobResponse viewJobs() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'viewJobs'");
    }

}
