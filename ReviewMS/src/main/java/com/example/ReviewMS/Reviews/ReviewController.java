package com.example.ReviewMS.Reviews;


import com.example.ReviewMS.Reviews.dto.ReviewMessage;
import com.example.ReviewMS.Reviews.messaging.ReviewMessageProducer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    public final ReviewService reviewService;
    private ReviewMessageProducer reviewMessageProducer;


    public ReviewController(ReviewService reviewService, ReviewMessageProducer reviewMessageProducer) {
        this.reviewService = reviewService;
        this.reviewMessageProducer = reviewMessageProducer;
    }


    @GetMapping
    public ResponseEntity<List<Review>> getReviews(@RequestParam Long companyId) {
        List<Review> reviews = reviewService.getAllReview(companyId);
        if (reviews != null) {
            return new ResponseEntity<>(reviews, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }


    @GetMapping("/{reviewId}")
    public ResponseEntity<Review> getById(@PathVariable Long reviewId) {
        Review review = reviewService.getById(reviewId);
        if (review != null) {
            return new ResponseEntity<>(review, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }

    @PostMapping
    public ResponseEntity<String> postReview(@RequestParam Long companyId, @RequestBody Review review) {
        boolean company = reviewService.postReview(companyId, review);

        if (company) {
            reviewMessageProducer.sendMessage(review);
            return new ResponseEntity<>("Thanks for you heartfelt feedback", HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("Company not found add company first", HttpStatus.NOT_FOUND);
        }
    }


    @PutMapping("/{reviewId}")
    public ResponseEntity<String> updateReview(@PathVariable Long reviewId, @RequestBody Review updatereview) {

        boolean isupdated = reviewService.updateReview(reviewId, updatereview);
        if (isupdated) {
            return new ResponseEntity<>("Your review for company id x is updated", HttpStatus.OK);
        }
        return new ResponseEntity<>("Your review id not found or company not exist", HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<String> deleteReview(@PathVariable Long reviewId) {

        boolean isdeleted = reviewService.deleteReview(reviewId);
        if (isdeleted) {
            return new ResponseEntity<>("Your review for company id x is updated", HttpStatus.OK);
        }
        return new ResponseEntity<>("Your review id not found or company not exist", HttpStatus.NOT_FOUND);
    }

    @GetMapping("/getAverage")
    public Double getCompanyReviewAvg(@RequestParam Long companyId){
        List<Review> li = reviewService.getAllReview(companyId);
        return li.stream().mapToDouble(Review::getRating).average().orElse(0.0);
    }


}
