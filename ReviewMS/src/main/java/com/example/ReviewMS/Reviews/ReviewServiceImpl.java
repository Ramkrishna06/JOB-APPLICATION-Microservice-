package com.example.ReviewMS.Reviews;


import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {


    public final ReviewRepo reviewRepo;

    public ReviewServiceImpl(ReviewRepo reviewRepo) {
        this.reviewRepo = reviewRepo;
    }


    @Override
    public List<Review> getAllReview(Long companyId) {
//      You'd be asking: "Find me all Reviews that belong to Company 5"
//      select * from reviews where company_id  = companyId
        return reviewRepo.findByCompanyId(companyId);
//   You'd be asking: "Find me the Review with ID = 5"
//        return reviewRepo.findBy(companyId);
    }


    @Override
    public Review getById(Long reviewId) {
        return  reviewRepo.findById(reviewId).orElse(null);

    }


//    for understanding the flow of extracting and saving in terms of database
//    companyId = 7
//     |
//     ↓
//companyService.getCompanyById(7)  →  returns full Company object (id=7, name="Google"...)
//     |
//     ↓
//review.setCompany(company)        →  Java holds full object in memory
//     |
//     ↓
//reviewRepo.save(review)           →  Hibernate sees @ManyToOne, extracts id=7
//     |
//     ↓
//DB stores → review_id=1, content="Great", rating=5.0, company_id=7



    @Override
    public boolean postReview(Long companyId, Review review) {
        if (companyId != null && review !=null) {
            review.setCompanyId(companyId);
            reviewRepo.save(review);
            return true;
        }
        return false;
    }



    @Override
    public boolean updateReview(Long reviewId, Review updatedreview) {
        Review review = reviewRepo.findById(reviewId).orElse(null);
        if (review != null) {
// not need prev impl     Simply links the Review object to the Company object in memory.
//            review.setCompany(company); //review has foregin_key company_id it takes set compnay_id(oveerride it if have)
            review.setTitle(updatedreview.getTitle());
            review.setDescription(updatedreview.getDescription());
            review.setRating(updatedreview.getRating());
            review.setCompanyId(updatedreview.getCompanyId());
            reviewRepo.save(review);
            return true;
        }
        return false;


//      Company company =companyService.getCompanyById(companyId);
//      Review toupdate =company.getReviews().stream().filter(review1 -> review1.getId().equals(reviewId)).findFirst().orElse(null);
//                if(toupdate != null){
//                    toupdate.setTitle(review.getTitle());
//                    toupdate.setDescription(review.getDescription());
//                    toupdate.setRating(review.getRating());
//                    //toupdate.setCompany(review.getCompany());
//                    reviewRepo.save(toupdate);
//                    return true;
//                }
        //return false;
    }

    @Override
    public boolean deleteReview(Long reviewId) {
        //we are find compnay as review is there in review and company also
        Review review = reviewRepo.findById(reviewId).orElse(null);
        if (review != null) {
            reviewRepo.delete(review);
            return true;
        }
        return false;
    }

}
