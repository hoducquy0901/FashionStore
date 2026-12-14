package com.fashionstore.controller;

import com.fashionstore.repository.CategoryRepository;
import com.fashionstore.repository.ProductRepository;
import com.fashionstore.entity.Discount;
import com.fashionstore.entity.Product;
import com.fashionstore.service.DiscountService;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final DiscountService discountService;

    public HomeController(CategoryRepository categoryRepository, ProductRepository productRepository,
                          DiscountService discountService) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.discountService = discountService;
    }

    @GetMapping("/")
    public String home(Model model, Principal principal) {
        model.addAttribute("categories", categoryRepository.findByParentCategoryIdIsNullAndStatus("ACTIVE"));
        List<Product> products = productRepository.findTop8ByStatusOrderByCreatedAtDesc("ACTIVE");
        List<Product> activeProducts = productRepository.findByStatus("ACTIVE");
        Map<Integer, Discount> discountsById = discountService.activeForProducts(activeProducts);
        Map<Integer, Discount> productDiscounts = activeProducts.stream()
                .filter(product -> discountsById.containsKey(product.getDiscountId()))
                .collect(Collectors.toMap(Product::getProductId,
                        product -> discountsById.get(product.getDiscountId())));
        model.addAttribute("products", products);
        model.addAttribute("discounts", productDiscounts);
        model.addAttribute("salePrices", products.stream().collect(Collectors.toMap(Product::getProductId,
                product -> discountService.discountedPrice(product.getBasePrice(), productDiscounts.get(product.getProductId())))));
        List<Product> discountedProducts = activeProducts.stream()
                .filter(product -> productDiscounts.containsKey(product.getProductId()))
                .sorted((first, second) -> second.getProductId().compareTo(first.getProductId()))
                .limit(8).toList();
        Map<Integer, Discount> discountedProductRules = productDiscounts;
        model.addAttribute("discountedProducts", discountedProducts);
        model.addAttribute("discountedRules", discountedProductRules);
        model.addAttribute("discountedPrices", discountedProducts.stream().collect(Collectors.toMap(Product::getProductId,
                product -> discountService.discountedPrice(product.getBasePrice(), discountedProductRules.get(product.getProductId())))));
        model.addAttribute("title", "Sản phẩm mới nhất");
        model.addAttribute("username", principal != null ? principal.getName() : null);
        return "home";
    }
}
