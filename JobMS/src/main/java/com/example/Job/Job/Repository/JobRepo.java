package com.example.Job.Job.Repository;

import com.example.Job.Job.Model.Job;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepo extends JpaRepository<Job,Long> {


}
