package com.fashionstore.service;

import com.fashionstore.dto.DiscountForm;
import com.fashionstore.entity.Discount;
import com.fashionstore.entity.Product;
import com.fashionstore.repository.DiscountRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DiscountService {
    private static final Set<String> TYPES = Set.of("PERCENTAGE", "FIXED_AMOUNT");

    private final DiscountRepository discountRepository;

    public DiscountService(DiscountRepository discountRepository) {
        this.discountRepository = discountRepository;
    }

    @Transactional(readOnly = true)
    public List<Discount> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return discountRepository.findAllByOrderByCreatedAtDesc();
        }
        return discountRepository.findByDiscountNameContainingIgnoreCaseOrderByCreatedAtDesc(keyword.trim());
    }

    @Transactional(readOnly = true)
    public List<Discount> findAll() {
        return discountRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Discount findById(Integer id) {
        return discountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chương trình giảm giá"));
    }

    @Transactional
    public Integer save(DiscountForm form, Integer actorId) {
        validate(form);
        Discount discount = form.getDiscountId() == null
                ? new Discount() : findById(form.getDiscountId());
        LocalDateTime now = LocalDateTime.now();
        if (form.getDiscountId() == null) {
            discount.setCreatedBy(actorId);
            discount.setCreatedAt(now);
            discount.setStatus("ACTIVE");
        } else {
            discount.setUpdatedBy(actorId);
        }
        discount.setDiscountName(form.getDiscountName().trim());
        discount.setDiscountType(form.getDiscountType());
        discount.setDiscountValue(form.getDiscountValue());
        discount.setMaxDiscountAmount(form.getMaxDiscountAmount());
        discount.setStartDate(form.getStartDate());
        discount.setEndDate(form.getEndDate());
        return discountRepository.save(discount).getDiscountId();
    }

    @Transactional
    public void toggleStatus(Integer id, Integer actorId) {
        Discount discount = findById(id);
        discount.setStatus("ACTIVE".equals(discount.getStatus()) ? "INACTIVE" : "ACTIVE");
        discount.setUpdatedBy(actorId);
        discountRepository.save(discount);
    }

    @Transactional(readOnly = true)
    public Map<Integer, Discount> activeForProducts(Collection<Product> products) {
        List<Integer> ids = products.stream().map(Product::getDiscountId)
                .filter(id -> id != null).distinct().toList();
        LocalDateTime now = LocalDateTime.now();
        Map<Integer, Discount> active = new HashMap<>();
        if (ids.isEmpty()) return active;
        discountRepository.findAllById(ids).stream()
                .filter(discount -> isActive(discount, now))
                .forEach(discount -> active.put(discount.getDiscountId(), discount));
        return active;
    }

    @Transactional(readOnly = true)
    public Discount activeForProduct(Product product) {
        if (product.getDiscountId() == null) return null;
        return activeForProducts(List.of(product)).get(product.getDiscountId());
    }

    public BigDecimal discountedPrice(BigDecimal originalPrice, Discount discount) {
        if (originalPrice == null || discount == null) return originalPrice;
        BigDecimal amount;
        if ("PERCENTAGE".equals(discount.getDiscountType())) {
            amount = originalPrice.multiply(discount.getDiscountValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            if (discount.getMaxDiscountAmount() != null) {
                amount = amount.min(discount.getMaxDiscountAmount());
            }
        } else {
            amount = discount.getDiscountValue();
        }
        amount = amount.min(originalPrice);
        return originalPrice.subtract(amount).max(BigDecimal.ZERO);
    }

    public BigDecimal discountAmount(BigDecimal originalPrice, Discount discount) {
        if (originalPrice == null) return BigDecimal.ZERO;
        BigDecimal discounted = discountedPrice(originalPrice, discount);
        return discounted == null ? BigDecimal.ZERO : originalPrice.subtract(discounted);
    }

    public boolean isActive(Discount discount, LocalDateTime now) {
        return "ACTIVE".equalsIgnoreCase(discount.getStatus())
                && discount.getStartDate() != null && !discount.getStartDate().isAfter(now)
                && discount.getEndDate() != null && !discount.getEndDate().isBefore(now);
    }

    private void validate(DiscountForm form) {
        if (!TYPES.contains(form.getDiscountType())) {
            throw new IllegalArgumentException("Loại giảm giá không hợp lệ");
        }
        if (form.getStartDate() == null || form.getEndDate() == null
                || form.getEndDate().isBefore(form.getStartDate())) {
            throw new IllegalArgumentException("Thời hạn giảm giá không hợp lệ");
        }
        if ("PERCENTAGE".equals(form.getDiscountType())
                && form.getDiscountValue().compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("Mức giảm theo phần trăm không được vượt quá 100%");
        }
    }
}
