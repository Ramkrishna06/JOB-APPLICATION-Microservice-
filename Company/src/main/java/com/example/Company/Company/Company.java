package com.example.Company.Company;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long  id;
    private String name;
    private String description;
    private Double avgRating;

//  Simple rule — mappedBy always goes on the side that does NOT have the
//  foreign key column in the database.

//    Table that HAS foreign key column   → @ManyToOne (owner, NO mappedBy)
//Table that has NO foreign key column → @OneToMany (non-owner, ADD mappedBy)


    public Double getAvgRating() {
        return avgRating;
    }

    public void setAvgRating(Double avgRating) {
        this.avgRating = avgRating;
    }

    //this for JPA
    public Company() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }




}
