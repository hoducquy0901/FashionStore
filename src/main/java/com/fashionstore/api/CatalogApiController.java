package com.fashionstore.api;

import com.fashionstore.api.ApiDtos.*;
import com.fashionstore.entity.Product;
import com.fashionstore.entity.ProductImage;
import com.fashionstore.entity.ProductVariant;
import com.fashionstore.repository.CategoryRepository;
import com.fashionstore.repository.ProductRepository;
import com.fashionstore.repository.ProductVariantRepository;
import com.fashionstore.service.ProductReviewService;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/catalog")
public class CatalogApiController {
    private final CategoryRepository categories; private final ProductRepository products;
    private final ProductVariantRepository variants; private final ProductReviewService reviews;
    public CatalogApiController(CategoryRepository categories, ProductRepository products, ProductVariantRepository variants, ProductReviewService reviews) {
        this.categories = categories; this.products = products; this.variants = variants; this.reviews = reviews;
    }
    @GetMapping("/categories")
    public List<ApiDtos.Category> categories() { return categories.findByParentCategoryIdIsNullAndStatus("ACTIVE").stream().map(c -> new ApiDtos.Category(c.getCategoryId(), c.getCategoryName())).toList(); }
    @GetMapping("/home")
    public ProductList home() { return new ProductList("Sản phẩm mới nhất", products.findTop8ByStatusOrderByCreatedAtDesc("ACTIVE").stream().map(ApiMapper::card).toList()); }
    @GetMapping("/categories/{id}/products")
    public ProductList byCategory(@PathVariable Integer id) {
        var category = categories.findById(id).filter(c -> "ACTIVE".equalsIgnoreCase(c.getStatus())).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy danh mục"));
        return new ProductList(category.getCategoryName(), products.findByCategoryIdAndStatus(id, "ACTIVE").stream().map(ApiMapper::card).toList());
    }
    @GetMapping("/products/{id}")
    public ProductDetail product(@PathVariable Integer id) {
        Product p = products.findById(id).filter(x -> "ACTIVE".equalsIgnoreCase(x.getStatus())).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm"));
        List<ProductImage> imgs = new ArrayList<>(p.getImages());
        imgs.sort(Comparator.comparing((ProductImage i) -> !Boolean.TRUE.equals(i.getMain())));
        List<ProductVariant> active = variants.findByProduct_ProductIdAndStatus(id, "ACTIVE");
        Map<Integer,Color> colors = new TreeMap<>(); Map<Integer,Size> sizes = new TreeMap<>();
        for (ProductVariant v : active) {
            if (v.getColor() != null) colors.putIfAbsent(v.getColor().getColorId(), new Color(v.getColor().getColorId(), v.getColor().getColorName(), v.getColor().getColorHex()));
            if (v.getSize() != null) sizes.putIfAbsent(v.getSize().getSizeId(), new Size(v.getSize().getSizeId(), v.getSize().getSizeName()));
        }
        BigDecimal min = active.stream().map(ProductVariant::getPrice).filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(p.getBasePrice());
        BigDecimal max = active.stream().map(ProductVariant::getPrice).filter(Objects::nonNull).max(Comparator.naturalOrder()).orElse(p.getBasePrice());
        return new ProductDetail(id, p.getProductName(), p.getBrand(), p.getDescription(), p.getBasePrice(), min,
                min != null && max != null && min.compareTo(max) != 0,
                imgs.stream().map(i -> new Image(i.getImageId(), i.getImageUrl(), Boolean.TRUE.equals(i.getMain()), i.getVariantId())).toList(),
                active.stream().map(v -> new Variant(v.getVariantId(), v.getColor() == null ? null : v.getColor().getColorId(), v.getSize() == null ? null : v.getSize().getSizeId(), v.getPrice())).toList(),
                List.copyOf(colors.values()), List.copyOf(sizes.values()));
    }
    @GetMapping("/products/{id}/reviews")
    public ReviewSummary productReviews(@PathVariable Integer id) {
        if (!products.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm");
        var result = reviews.getVisibleReviews(id);
        List<Review> visible = result.reviews().stream().map(r -> new Review(r.getRating(), r.getComment(), r.getCreatedAt() == null ? "" : r.getCreatedAt().toString())).toList();
        return new ReviewSummary(result.averageRating(), visible.size(), visible);
    }
}
