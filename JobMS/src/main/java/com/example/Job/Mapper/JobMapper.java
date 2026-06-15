package com.example.Job.Mapper;

import com.example.Job.Job.Model.Job;
import com.example.Job.dto.JobDTO;
import com.example.Job.external.Company;
import com.example.Job.external.Review;

import java.util.List;

public class JobMapper {
    public static JobDTO mapToJobWithCompany_ReviewDTO(Job job, Company company, List<Review> reviews) {
        JobDTO jobDTO = new JobDTO();

        jobDTO.setId(job.getId());
        jobDTO.setTitle(job.getTitle());
        jobDTO.setDescription(job.getDescription());
        jobDTO.setMaxSalary(job.getMaxSalary());
        jobDTO.setMinSalary(job.getMinSalary());
        jobDTO.setLocation(job.getLocation());
        jobDTO.setCompany(company);
        jobDTO.setReviews(reviews);
        return jobDTO;
    }
}
