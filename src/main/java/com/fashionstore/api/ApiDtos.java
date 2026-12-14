package com.fashionstore.api;

import java.math.BigDecimal;
import java.util.List;

public final class ApiDtos {
    private ApiDtos() {}
    public record Me(boolean authenticated, String email, String fullName, boolean admin, boolean staff, int cartCount) {}
    public record Category(Integer id, String name) {}
    public record ProductCard(Integer id, String name, String brand, BigDecimal price, String imageUrl) {}
    public record ProductList(String title, List<ProductCard> products) {}
    public record Image(Integer id, String url, boolean main, Integer variantId) {}
    public record Variant(Integer id, Integer colorId, Integer sizeId, BigDecimal price) {}
    public record Color(Integer id, String name, String code) {}
    public record Size(Integer id, String name) {}
    public record ProductDetail(Integer id, String name, String brand, String description, BigDecimal basePrice,
            BigDecimal minPrice, boolean hasRange, List<Image> images, List<Variant> variants,
            List<Color> colors, List<Size> sizes) {}
    public record Review(Integer rating, String comment, String createdAt) {}
    public record ReviewSummary(BigDecimal average, int count, List<Review> reviews) {}
    public record OrderReviewItem(Integer detailId, Integer productId, String productName, String imageUrl,
            boolean reviewed, Integer rating, String comment) {}
    public record OrderReviewPage(String orderCode, List<OrderReviewItem> items) {}
    public record CartLine(Integer cartItemId, Integer variantId, Integer productId, String productName,
            String imageUrl, String color, String size, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {}
    public record Cart(List<CartLine> items, BigDecimal total, int count) {}
    public record Address(Integer id, String receiverName, String phone, String province, String district,
            String ward, String addressDetail, boolean defaultAddress) {}
    public record Profile(String fullName, String phone) {}
    public record Checkout(List<CartLine> items, BigDecimal total, BigDecimal shippingFee,
            BigDecimal finalAmount, List<Address> addresses, Profile profile) {}
    public record OrderRow(String code, String createdAt, String status, BigDecimal finalAmount) {}
    public record Payment(String method, String status, BigDecimal amount, String paidAt) {}
    public record OrderLine(Integer detailId, Integer productId, String productName, String color, String size,
            BigDecimal unitPrice, int quantity, BigDecimal subTotal) {}
    public record Bank(String name, String account, String owner) {}
    public record OrderDetail(String orderCode, String status, String createdAt, BigDecimal total,
            BigDecimal shippingFee, BigDecimal finalAmount, Address address, Payment payment,
            List<OrderLine> items, Bank bank) {}
}
