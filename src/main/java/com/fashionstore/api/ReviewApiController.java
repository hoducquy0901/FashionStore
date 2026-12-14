package com.fashionstore.api;

import com.fashionstore.dto.ReviewForm;
import com.fashionstore.entity.Review;
import com.fashionstore.exception.OrderException;
import com.fashionstore.service.ReviewService;
import com.fashionstore.service.ReviewService.ReviewPage;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders/{code}/review")
public class ReviewApiController {
    private final ReviewService reviews;
    public ReviewApiController(ReviewService reviews) { this.reviews = reviews; }
    @GetMapping public ResponseEntity<?> page(@PathVariable String code, Principal p) {
        ReviewPage page = reviews.getReviewPage(p.getName(), code);
        Map<Integer,Review> submitted = new HashMap<>(); page.reviews().forEach(r -> submitted.put(r.getOrderDetailId(), r));
        List<ApiDtos.OrderReviewItem> items = page.details().stream().map(d -> {
            Review review = submitted.get(d.getOrderDetailId());
            return new ApiDtos.OrderReviewItem(d.getOrderDetailId(), d.getVariant().getProduct().getProductId(),
                    d.getVariant().getProduct().getProductName(), d.getVariant().getProduct().getMainImageUrl(),
                    review != null, review == null ? null : review.getRating(), review == null ? null : review.getComment());
        }).toList();
        return ResponseEntity.ok(new ApiDtos.OrderReviewPage(code, items));
    }
    @PostMapping("/{detailId}") public ResponseEntity<?> submit(@PathVariable String code, @PathVariable Integer detailId,
            @Valid @RequestBody ReviewForm form, BindingResult result, Principal p) {
        if (result.hasErrors()) {
            Map<String,String> errors = new LinkedHashMap<>(); result.getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
            return ResponseEntity.badRequest().body(Map.of("message", "Dữ liệu không hợp lệ", "errors", errors));
        }
        reviews.createReview(p.getName(), code, detailId, form); return ResponseEntity.ok(Map.of("message", "Cảm ơn bạn đã gửi đánh giá"));
    }
}
