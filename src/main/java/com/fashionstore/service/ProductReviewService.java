package com.fashionstore.service;

import com.fashionstore.entity.Review;
import com.fashionstore.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ProductReviewService {
    private final ReviewRepository reviewRepository;

    public ProductReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public ProductReviews getVisibleReviews(Integer productId) {
        List<Review> reviews = reviewRepository.findByProductIdAndStatusOrderByCreatedAtDesc(productId, "VISIBLE");
        BigDecimal average = reviews.isEmpty()
                ? BigDecimal.ZERO
                : reviews.stream().map(Review::getRating).map(BigDecimal::valueOf)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(reviews.size()), 1, RoundingMode.HALF_UP);
        return new ProductReviews(reviews, average);
    }

    public record ProductReviews(List<Review> reviews, BigDecimal averageRating) { }
}
