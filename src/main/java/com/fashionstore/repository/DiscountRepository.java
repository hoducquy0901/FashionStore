package com.fashionstore.repository;

import com.fashionstore.entity.Discount;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiscountRepository extends JpaRepository<Discount, Integer> {
    List<Discount> findAllByOrderByCreatedAtDesc();
    List<Discount> findByDiscountNameContainingIgnoreCaseOrderByCreatedAtDesc(String discountName);
}
