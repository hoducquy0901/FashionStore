package com.fashionstore.service;

import com.fashionstore.dto.ReviewForm;
import com.fashionstore.entity.OrderDetail;
import com.fashionstore.entity.Orders;
import com.fashionstore.entity.Review;
import com.fashionstore.entity.User;
import com.fashionstore.exception.OrderException;
import com.fashionstore.repository.OrderDetailRepository;
import com.fashionstore.repository.OrdersRepository;
import com.fashionstore.repository.ReviewRepository;
import com.fashionstore.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewService {
    private final UserRepository userRepository;
    private final OrdersRepository ordersRepository;
    private final OrderDetailRepository detailRepository;
    private final ReviewRepository reviewRepository;

    public ReviewService(UserRepository userRepository, OrdersRepository ordersRepository,
                         OrderDetailRepository detailRepository, ReviewRepository reviewRepository) {
        this.userRepository = userRepository;
        this.ordersRepository = ordersRepository;
        this.detailRepository = detailRepository;
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public ReviewPage getReviewPage(String email, String orderCode) {
        User user = currentUser(email);
        Orders order = ownedOrder(user.getUserId(), orderCode);
        if (!"SHIPPED".equals(order.getOrderStatus())) {
            throw new OrderException("Chỉ có thể đánh giá đơn hàng đã bàn giao");
        }
        List<OrderDetail> details = detailRepository.findDetailedByOrderId(order.getOrderId());
        List<Integer> detailIds = details.stream().map(OrderDetail::getOrderDetailId).toList();
        List<Review> reviews = detailIds.isEmpty() ? List.of() : reviewRepository.findByOrderDetailIdIn(detailIds);
        return new ReviewPage(order, details, reviews);
    }

    @Transactional
    public void createReview(String email, String orderCode, Integer orderDetailId, ReviewForm form) {
        User user = currentUser(email);
        Orders order = ownedOrder(user.getUserId(), orderCode);
        if (!"SHIPPED".equals(order.getOrderStatus())) {
            throw new OrderException("Chỉ có thể đánh giá đơn hàng đã bàn giao");
        }
        OrderDetail detail = detailRepository.findById(orderDetailId)
                .filter(item -> order.getOrderId().equals(item.getOrderId()))
                .orElseThrow(() -> new OrderException("Sản phẩm không thuộc đơn hàng này"));
        if (reviewRepository.findByOrderDetailId(orderDetailId).isPresent()) {
            throw new OrderException("Sản phẩm này đã được đánh giá");
        }

        Review review = new Review();
        review.setUserId(user.getUserId());
        review.setProductId(detail.getVariant().getProduct().getProductId());
        review.setOrderDetailId(orderDetailId);
        review.setRating(form.getRating());
        String comment = form.getComment() == null ? "" : form.getComment().trim();
        review.setComment(comment.isEmpty() ? null : comment);
        review.setStatus("PENDING");
        review.setCreatedAt(LocalDateTime.now());
        reviewRepository.save(review);
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new OrderException("Không tìm thấy tài khoản"));
    }

    private Orders ownedOrder(Integer userId, String orderCode) {
        return ordersRepository.findByOrderCode(orderCode)
                .filter(order -> userId.equals(order.getUserId()))
                .orElseThrow(() -> new OrderException("Không tìm thấy đơn hàng"));
    }

    public record ReviewPage(Orders order, List<OrderDetail> details, List<Review> reviews) { }
}
