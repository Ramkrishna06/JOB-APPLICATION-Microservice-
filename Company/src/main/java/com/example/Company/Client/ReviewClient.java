package com.example.Company.Client;


import com.example.Company.Company.Company;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
//url overrides eureka
@FeignClient(name = "REVIEW" , url = "${review-service.url}")
public interface ReviewClient {

    @GetMapping("/reviews/getAverage")
    Double getAvg(@RequestParam("companyId") Long companyId);

}
