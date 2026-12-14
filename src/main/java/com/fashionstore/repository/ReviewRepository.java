package com.fashionstore.repository;

import com.fashionstore.entity.Review;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    List<Review> findByOrderDetailIdIn(Collection<Integer> orderDetailIds);
    Optional<Review> findByOrderDetailId(Integer orderDetailId);
    List<Review> findByProductIdAndStatusOrderByCreatedAtDesc(Integer productId, String status);
    @Query("select r from Review r where (:status = '' or upper(r.status) = upper(:status)) "
            + "and (:rating = 0 or r.rating = :rating) order by r.createdAt desc, r.reviewId desc")
    List<Review> searchForAdmin(@Param("status") String status, @Param("rating") Integer rating);
}
