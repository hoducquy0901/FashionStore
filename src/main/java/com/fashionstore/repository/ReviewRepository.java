package com.fashionstore.repository;

import com.fashionstore.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    List<Review> findByOrderDetailIdIn(Collection<Integer> orderDetailIds);
    Optional<Review> findByOrderDetailId(Integer orderDetailId);
    List<Review> findByProductIdAndStatusOrderByCreatedAtDesc(Integer productId, String status);
}
