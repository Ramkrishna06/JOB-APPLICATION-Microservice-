package com.example.Job.Job.Service;

import com.example.Job.Client.CompanyClient;
import com.example.Job.Client.ReviewClient;
import com.example.Job.Job.Model.Job;
import com.example.Job.Job.Repository.JobRepo;
import com.example.Job.Mapper.JobMapper;
import com.example.Job.dto.JobDTO;
import com.example.Job.external.Company;
import com.example.Job.external.Review;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Service
public class JobServiceImpl implements JobService {

    // public  List<Job> jobs = new ArrayList<>();
    public final JobRepo jobRepo;


    @Autowired
    RestTemplate restTemplateIntelligent;

    private final CompanyClient companyClient;
    private final ReviewClient reviewClient;

    public JobServiceImpl(JobRepo jobRepo, CompanyClient companyClient, ReviewClient reviewClient) {
        this.jobRepo = jobRepo;
        this.companyClient = companyClient;
        this.reviewClient = reviewClient;
    }

    int attempt =0;
    @Override
//    @CircuitBreaker(name = "companyBreaker",fallbackMethod = "companyBreakerFallback")
//    @Retry(name = "companyBreaker",fallbackMethod = "companyBreakerFallback")
    @RateLimiter(name = "companyBreaker",fallbackMethod = "companyBreakerFallback")
    public List<JobDTO> findAll() {
        System.out.println("Attempts"+ ++attempt);
        List<Job> jobs = jobRepo.findAll();
        List<JobDTO> jobDTOS = new ArrayList<>();
        RestTemplate restTemplate = new RestTemplate();

//        for(Job job : jobs){
//            JobWIthCompanyDTO obj = new JobWIthCompanyDTO();
//            obj.setJob(job);
//            //Company company = restTemplate.getForObject("http://locahost:8081/company/" + job.getCompanyId(),Company.class);
//            Company company = restTemplateIntelligent.getForObject("http://COMPANY/company/" + job.getCompanyId(),Company.class);
//            obj.setCompany(company);
//            jobWIthCompanyDTOs.add(obj);
//        }
//        return jobWIthCompanyDTOs;
//
//
        for (Job job : jobs) {
            JobDTO res = covertToDTO(job);
            jobDTOS.add(res);
        }
        return jobDTOS;

//        RestTemplate restTemplate = new RestTemplate();
//         Company company= restTemplate.getForObject("http://localhost:8081/company/1", Company.class);
//        System.out.println(company.getId());
//        System.out.println(company.getName());
//        return jobRepo.findAll();
//        return jobs;
    }


    public List<String> companyBreakerFallback(Exception e){
        List<String> li = new ArrayList<>();
        li.add("this is the dummy response comes form fall back method of resilence4j");
        return li;
    }

    @Override
    public void createJob(@RequestBody Job postJob) {
        jobRepo.save(postJob);
//        jobs.add(postJob);
    }

    @Override
    public JobDTO findById(Long Id) {
        Job job = jobRepo.findById(Id).orElse(null);
        return covertToDTO(job);


        //return jobRepo.findById(Id).orElse(null);

//        for(Job job : jobs){
//            if(job.getId().equals(Id)){
//                return job;
//            }
//        }
//        return null;
    }





    @Override
    public boolean deleteById(Long Id) {
        try {
            jobRepo.deleteById(Id);
            return true;
        } catch (Exception e) {
            return false;
        }

//        Iterator<Job> iterator = jobs.iterator();
//        while (iterator.hasNext()){
//            Job job = iterator.next();
//            if(job.getId().equals(Id)){
//                iterator.remove();
//                return true;
//            }
//        }
//        return false;
    }

    @Override
    public boolean updateJob(Long id, @RequestBody Job values) {
        //here we can use noraml for loop also as we are not removing or adding something
        Optional<Job> optionalJob = jobRepo.findById(id);
//        Iterator<Job> iterator = jobs.iterator();
        if (optionalJob.isPresent()) {
            Job job = optionalJob.get();
            job.setDescription(values.getDescription());
            job.setMaxSalary(values.getMaxSalary());
            job.setMinSalary(values.getMinSalary());
            job.setTitle(values.getTitle());
            job.setLocation(values.getLocation());

            jobRepo.save(job);
            return true;
        }
        return false;
    }


    public JobDTO covertToDTO(Job job) {

        Company company = companyClient.getCompany(job.getCompanyId());
        List<Review> reviewResponse = reviewClient.getReviews(job.getCompanyId());

        //objDTO.setCompany(company);
        JobDTO jobDTO = JobMapper.mapToJobWithCompany_ReviewDTO(job, company, reviewResponse);
        //return objDTO;
        return jobDTO;
    }

//initial method using rest template
//    public JobDTO covertToDTO(Job job) {
////        this is half of used in hardcoded url rest-template request
////        JobWIthCompanyDTO objDTO = new JobWIthCompanyDTO();
////        objDTO.setJob(job);
//
//        Company company = restTemplateIntelligent.getForObject("http://COMPANY/company/" + job.getCompanyId(), Company.class);
//        ResponseEntity<List<Review>> reviewResponse = restTemplateIntelligent.exchange(
//                "http://REVIEW/reviews?companyId=" + job.getCompanyId(),
//                HttpMethod.GET,
//                null,
//                new ParameterizedTypeReference<List<Review>>() {
//                });
//
//        List<Review> reviews = reviewResponse.getBody();
//        //objDTO.setCompany(company);
//        JobDTO jobDTO = JobMapper.mapToJobWithCompany_ReviewDTO(job, company, reviews);
//        //return objDTO;
//        return jobDTO;
//    }
}
