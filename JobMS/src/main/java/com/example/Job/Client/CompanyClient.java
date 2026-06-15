package com.example.Job.Client;


import com.example.Job.external.Company;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

    @FeignClient(name = "COMPANY" , url = "${company-service.url}")
public interface CompanyClient {

    @GetMapping("/company/{Id}")
    Company getCompany(@PathVariable Long Id);
}
