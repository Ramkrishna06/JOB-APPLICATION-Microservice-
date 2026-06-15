package com.example.ReviewMS.Reviews;

import java.util.List;

public interface ReviewService {
    List<Review> getAllReview(Long companyId);

     Review getById(Long id);

    boolean postReview(Long companyId ,Review review);

    boolean updateReview(Long reviewId, Review updatedreviewreview);

    boolean deleteReview(Long reviewId);

}
