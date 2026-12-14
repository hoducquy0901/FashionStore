package com.fashionstore.controller;

import com.fashionstore.entity.Color;
import com.fashionstore.entity.Product;
import com.fashionstore.entity.ProductImage;
import com.fashionstore.entity.ProductVariant;
import com.fashionstore.entity.Size;
import com.fashionstore.repository.ProductRepository;
import com.fashionstore.repository.ProductVariantRepository;
import com.fashionstore.service.ProductReviewService;
import com.fashionstore.entity.Discount;
import com.fashionstore.service.DiscountService;
import com.fashionstore.service.ProductReviewService.ProductReviews;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class ProductController {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductReviewService productReviewService;
    private final DiscountService discountService;

    public ProductController(ProductRepository productRepository, ProductVariantRepository variantRepository,
                             ProductReviewService productReviewService, DiscountService discountService) {
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.productReviewService = productReviewService;
        this.discountService = discountService;
    }

    @GetMapping("/product/{id}")
    public String detail(@PathVariable Integer id, Model model) {
        Product product = productRepository.findById(id)
                .filter(p -> "ACTIVE".equalsIgnoreCase(p.getStatus()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // Ảnh: ảnh chính lên đầu
        List<ProductImage> images = new ArrayList<>(product.getImages());
        images.sort(Comparator.comparing((ProductImage i) -> !Boolean.TRUE.equals(i.getMain())));
        List<ProductImage> productImages = images.stream().filter(image -> image.getVariantId() == null).toList();
        List<ProductImage> variantImages = images.stream().filter(image -> image.getVariantId() != null).toList();

        // Biến thể, danh sách màu và size (không trùng)
        List<ProductVariant> variants = variantRepository.findByProduct_ProductIdAndStatus(id, "ACTIVE");
        TreeMap<Integer, Color> colors = new TreeMap<>();
        TreeMap<Integer, Size> sizes = new TreeMap<>();
        for (ProductVariant v : variants) {
            if (v.getColor() != null) colors.putIfAbsent(v.getColor().getColorId(), v.getColor());
            if (v.getSize() != null) sizes.putIfAbsent(v.getSize().getSizeId(), v.getSize());
        }

        BigDecimal min = variants.stream().map(ProductVariant::getPrice).filter(Objects::nonNull)
                .min(Comparator.naturalOrder()).orElse(product.getBasePrice());
        BigDecimal max = variants.stream().map(ProductVariant::getPrice).filter(Objects::nonNull)
                .max(Comparator.naturalOrder()).orElse(product.getBasePrice());
        Discount discount = discountService.activeForProduct(product);
        BigDecimal discountedMin = discountService.discountedPrice(min, discount);
        BigDecimal discountedMax = discountService.discountedPrice(max, discount);

        model.addAttribute("product", product);
        model.addAttribute("discount", discount);
        model.addAttribute("images", images);
        model.addAttribute("productImages", productImages);
        model.addAttribute("variantImages", variantImages);
        model.addAttribute("variantColorById", variants.stream()
                .filter(variant -> variant.getColor() != null)
                .collect(Collectors.toMap(ProductVariant::getVariantId,
                        variant -> variant.getColor().getColorId(), (first, second) -> first)));
        model.addAttribute("mainImage", images.isEmpty() ? null : images.get(0).getImageUrl());
        model.addAttribute("variants", variants);
        model.addAttribute("colors", colors.values());
        model.addAttribute("sizes", sizes.values());
        model.addAttribute("minPrice", discountedMin);
        model.addAttribute("originalMinPrice", min);
        model.addAttribute("hasDiscount", discount != null && discountedMin.compareTo(min) < 0);
        model.addAttribute("hasRange", min != null && max != null && min.compareTo(max) != 0);
        model.addAttribute("maxPrice", discountedMax);
        ProductReviews reviews = productReviewService.getVisibleReviews(id);
        model.addAttribute("productReviews", reviews.reviews());
        model.addAttribute("averageRating", reviews.averageRating());
        return "product-detail";
    }
}
