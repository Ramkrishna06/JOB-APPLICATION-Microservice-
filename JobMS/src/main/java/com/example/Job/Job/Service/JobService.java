package com.example.Job.Job.Service;


import com.example.Job.Job.Model.Job;
import com.example.Job.dto.JobDTO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;


public interface JobService {
    List<JobDTO> findAll();
    void createJob(@RequestBody Job postJob);
    JobDTO findById(@PathVariable Long Id);

    boolean deleteById(Long id);

    boolean updateJob(@PathVariable  Long id,@RequestBody Job values);
}
