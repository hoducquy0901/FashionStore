package com.fashionstore.controller;

import com.fashionstore.entity.Discount;
import com.fashionstore.entity.Product;
import com.fashionstore.repository.CategoryRepository;
import com.fashionstore.repository.ProductRepository;
import com.fashionstore.service.DiscountService;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProductSearchController {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final DiscountService discountService;

    public ProductSearchController(ProductRepository productRepository, CategoryRepository categoryRepository,
                                   DiscountService discountService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.discountService = discountService;
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String name,
                         @RequestParam(required = false) String brand,
                         @RequestParam(required = false) Integer categoryId,
                         @RequestParam(required = false) BigDecimal minPrice,
                         @RequestParam(required = false) BigDecimal maxPrice,
                         Model model, Principal principal) {
        String cleanName = clean(name);
        String cleanBrand = clean(brand);
        boolean hasMin = minPrice != null;
        boolean hasMax = maxPrice != null;
        String priceError = null;
        if (hasMin != hasMax) {
            priceError = "Vui lòng nhập cả mức giá thấp nhất và cao nhất.";
        } else if (hasMin && (minPrice.signum() < 0 || maxPrice.signum() < 0
                || minPrice.compareTo(maxPrice) >= 0)) {
            priceError = "Mức giá thấp nhất phải nhỏ hơn mức giá cao nhất và không được âm.";
        }

        List<Product> products = priceError == null
                ? productRepository.searchActive(cleanName, cleanBrand, categoryId, minPrice, maxPrice)
                : List.of();
        Map<Integer, Discount> activeDiscounts = discountService.activeForProducts(products);
        Map<Integer, Discount> productDiscounts = products.stream()
                .filter(product -> activeDiscounts.containsKey(product.getDiscountId()))
                .collect(Collectors.toMap(Product::getProductId,
                        product -> activeDiscounts.get(product.getDiscountId())));

        model.addAttribute("categories", categoryRepository.findAllByOrderByCategoryNameAsc().stream()
                .filter(category -> "ACTIVE".equalsIgnoreCase(category.getStatus())).toList());
        model.addAttribute("products", products);
        model.addAttribute("discounts", productDiscounts);
        model.addAttribute("salePrices", products.stream().collect(Collectors.toMap(Product::getProductId,
                product -> discountService.discountedPrice(product.getBasePrice(),
                        productDiscounts.get(product.getProductId())))));
        model.addAttribute("name", name);
        model.addAttribute("brand", brand);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("priceError", priceError);
        model.addAttribute("username", principal != null ? principal.getName() : null);
        return "search";
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
