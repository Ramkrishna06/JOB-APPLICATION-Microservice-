package com.example.Company.Company;

import com.example.Company.dto.ReviewMessage;

import java.util.List;

public interface CompanyService {

    boolean updatedata(Long id, Company updatecompany);

    List<Company>   getAll();

    void createCompany(Company company);

    Company getCompanyById(Long id);

    boolean removeCompany(Long id);

    public void updateCompanyRating(ReviewMessage reviewMessage);
}
