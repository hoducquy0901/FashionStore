package com.fashionstore.controller;

import com.fashionstore.entity.Category;
import com.fashionstore.entity.Product;
import com.fashionstore.repository.CategoryRepository;
import com.fashionstore.repository.ProductRepository;
import com.fashionstore.service.CartService;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog")
public class CatalogApiController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;

    public CatalogApiController(CategoryRepository categoryRepository, ProductRepository productRepository,
                                CartService cartService) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.cartService = cartService;
    }

    @GetMapping("/home")
    @Transactional(readOnly = true)
    public CatalogHome home(@RequestParam(required = false) Integer categoryId, Principal principal,
                            Authentication authentication, @RequestAttribute("_csrf") CsrfToken csrfToken) {
        List<CategoryItem> categories = categoryRepository.findByParentCategoryIdIsNullAndStatus("ACTIVE")
                .stream().map(category -> new CategoryItem(category.getCategoryId(), category.getCategoryName()))
                .toList();
        List<Product> products = categoryId == null
                ? productRepository.findTop8ByStatusOrderByCreatedAtDesc("ACTIVE")
                : productRepository.findByCategoryIdAndStatus(categoryId, "ACTIVE");
        String title = categoryId == null ? "Sản phẩm mới nhất"
                : categoryRepository.findById(categoryId).map(Category::getCategoryName).orElse("Danh mục");
        List<ProductItem> items = products.stream().map(product -> new ProductItem(product.getProductId(),
                product.getProductName(), product.getBrand(), product.getBasePrice(), product.getMainImageUrl()))
                .toList();
        String username = principal == null ? null : principal.getName();
        boolean admin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        int cartCount = username == null ? 0 : cartService.countItems(username);
        return new CatalogHome(categories, items, title, categoryId, username, admin, cartCount,
                csrfToken.getParameterName(), csrfToken.getToken());
    }

    public record CategoryItem(Integer id, String name) { }

    public record ProductItem(Integer id, String name, String brand, BigDecimal price, String imageUrl) { }

    public record CatalogHome(List<CategoryItem> categories, List<ProductItem> products, String title,
                              Integer activeCategoryId, String username, boolean admin, int cartCount,
                              String csrfParameter, String csrfToken) { }
}
