package com.example.Company.Company;

import com.example.Company.Client.ReviewClient;
import com.example.Company.dto.ReviewMessage;
import jakarta.ws.rs.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private  final ReviewClient reviewClient;

    public CompanyServiceImpl(CompanyRepository companyRepository ,ReviewClient reviewClient) {
        this.companyRepository = companyRepository;
        this.reviewClient = reviewClient;

    }



    public List<Company> getAll() {
        return companyRepository.findAll();
    }

    @Override
    public Company getCompanyById(Long id) {
        return companyRepository.findById(id).orElse(null);
    }

    public void createCompany(Company company) {
        companyRepository.save(company);
    }


    @Override
    public boolean updatedata(Long id, Company updatecompany) {
        Optional<Company> optionalCompany = companyRepository.findById(id);
        if(optionalCompany.isPresent()){
            Company company = optionalCompany.get();
            company.setName(updatecompany.getName());
            company.setDescription(updatecompany.getDescription());
            companyRepository.save(company);
            return true;
        }
        return false;
    }

    @Override
    public boolean removeCompany(Long id) {
        if(companyRepository.existsById(id)){
            companyRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public void updateCompanyRating(ReviewMessage reviewMessage) {
        System.out.println(reviewMessage.getDescription());
        Company company = companyRepository.findById(reviewMessage.getCompanyId())
                .orElseThrow(() -> new NotFoundException("Company not Found"));


        Double avgrating = reviewClient.getAvg(reviewMessage.getCompanyId());
        company.setAvgRating(avgrating);
        companyRepository.save(company);
    }
}
