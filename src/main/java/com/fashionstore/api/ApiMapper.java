package com.fashionstore.api;

import com.fashionstore.api.ApiDtos.*;
import com.fashionstore.entity.CartItem;
import com.fashionstore.entity.Product;
import com.fashionstore.entity.ProductVariant;
import java.math.BigDecimal;
import java.util.List;

final class ApiMapper {
    private ApiMapper() {}
    static ProductCard card(Product p) { return new ProductCard(p.getProductId(), p.getProductName(), p.getBrand(), p.getBasePrice(), p.getMainImageUrl()); }
    static CartLine line(CartItem it) {
        ProductVariant v = it.getVariant(); Product p = v.getProduct();
        return new CartLine(it.getCartItemId(), v.getVariantId(), p.getProductId(), p.getProductName(), p.getMainImageUrl(),
                v.getColor() == null ? null : v.getColor().getColorName(), v.getSize() == null ? null : v.getSize().getSizeName(),
                v.getPrice(), it.getQuantity(), it.getLineTotal());
    }
    static Cart cart(List<CartItem> items) {
        List<CartLine> lines = items.stream().map(ApiMapper::line).toList();
        BigDecimal total = items.stream().map(CartItem::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Cart(lines, total, items.stream().mapToInt(CartItem::getQuantity).sum());
    }
    static ApiDtos.Address address(com.fashionstore.entity.Address a) {
        return new ApiDtos.Address(a.getAddressId(), a.getReceiverName(), a.getPhone(), a.getProvince(), a.getDistrict(),
                a.getWard(), a.getAddressDetail(), Boolean.TRUE.equals(a.getDefaultAddress()));
    }
}
