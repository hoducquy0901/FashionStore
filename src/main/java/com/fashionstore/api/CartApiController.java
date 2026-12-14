package com.fashionstore.api;

import com.fashionstore.api.ApiDtos.Cart;
import com.fashionstore.entity.ProductVariant;
import com.fashionstore.service.CartService;
import java.security.Principal;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartApiController {
    public record Add(Integer variantId, Integer productId, Integer quantity) {}
    public record Quantity(Integer quantity) {}
    private final CartService carts;
    public CartApiController(CartService carts) { this.carts = carts; }
    @GetMapping public Cart cart(Principal p) { return ApiMapper.cart(carts.getItems(p.getName())); }
    @PostMapping("/items") public ResponseEntity<?> add(@RequestBody Add req, Principal p) {
        Optional<ProductVariant> variant = carts.resolveVariant(req.variantId(), req.productId());
        if (variant.isEmpty()) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("code", "NEED_VARIANT", "message", "Vui lòng chọn màu sắc và kích thước", "productId", req.productId() == null ? 0 : req.productId()));
        carts.addToCart(p.getName(), variant.get().getVariantId(), req.quantity() == null ? 1 : req.quantity());
        return ResponseEntity.ok(Map.of("count", carts.countItems(p.getName())));
    }
    @PutMapping("/items/{id}") public Cart update(@PathVariable Integer id, @RequestBody Quantity q, Principal p) {
        carts.updateQuantity(p.getName(), id, q.quantity() == null ? 0 : q.quantity()); return ApiMapper.cart(carts.getItems(p.getName()));
    }
    @DeleteMapping("/items/{id}") public Cart remove(@PathVariable Integer id, Principal p) { carts.remove(p.getName(), id); return ApiMapper.cart(carts.getItems(p.getName())); }
}
