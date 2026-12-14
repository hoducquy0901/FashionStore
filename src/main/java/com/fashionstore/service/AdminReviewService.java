package com.fashionstore.service;

import com.fashionstore.entity.Review;
import com.fashionstore.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminReviewService {
    private final ReviewRepository reviewRepository;

    public AdminReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public List<Review> search(String status, Integer rating) {
        String safeStatus = status == null ? "" : status.trim();
        if (!safeStatus.isEmpty() && !List.of("PENDING", "VISIBLE", "HIDDEN").contains(safeStatus.toUpperCase())) {
            safeStatus = "";
        }
        int safeRating = rating == null || rating < 0 || rating > 5 ? 0 : rating;
        return reviewRepository.searchForAdmin(safeStatus, safeRating);
    }

    @Transactional
    public boolean toggleVisibility(Integer reviewId) {
        Review review = reviewRepository.findById(reviewId).orElse(null);
        if (review == null) return false;
        review.setStatus("VISIBLE".equalsIgnoreCase(review.getStatus()) ? "HIDDEN" : "VISIBLE");
        return true;
    }
}
