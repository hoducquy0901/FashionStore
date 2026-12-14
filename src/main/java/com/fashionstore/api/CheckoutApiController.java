package com.fashionstore.api;

import com.fashionstore.dto.CheckoutForm;
import com.fashionstore.entity.CartItem;
import com.fashionstore.entity.Orders;
import com.fashionstore.entity.User;
import com.fashionstore.service.CartService;
import com.fashionstore.service.OrderService;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutApiController {
    public record Request(Integer addressId, String receiverName, String phone, String province, String district, String ward, String addressDetail, String paymentMethod, String note) {}
    private final CartService carts; private final OrderService orders;
    public CheckoutApiController(CartService carts, OrderService orders) { this.carts = carts; this.orders = orders; }
    @GetMapping public ResponseEntity<?> page(Principal p) {
        List<CartItem> items = carts.getItems(p.getName());
        if (items.isEmpty()) return ResponseEntity.status(409).body(Map.of("code", "EMPTY_CART", "message", "Giỏ hàng đang trống"));
        ApiDtos.Cart cart = ApiMapper.cart(items); BigDecimal fee = orders.shippingFee(cart.total()); User user = orders.getUser(p.getName());
        return ResponseEntity.ok(new ApiDtos.Checkout(cart.items(), cart.total(), fee, cart.total().add(fee), orders.getAddresses(p.getName()).stream().map(ApiMapper::address).toList(), new ApiDtos.Profile(user == null ? null : user.getFullName(), user == null ? null : user.getPhone())));
    }
    @PostMapping public ResponseEntity<?> place(@RequestBody Request r, Principal p) {
        Map<String,String> errors = validate(r);
        if (!errors.isEmpty()) return ResponseEntity.badRequest().body(Map.of("message", "Dữ liệu không hợp lệ", "errors", errors));
        CheckoutForm f = new CheckoutForm(); f.setAddressId(r.addressId()); f.setReceiverName(r.receiverName()); f.setPhone(r.phone()); f.setProvince(r.province()); f.setDistrict(r.district()); f.setWard(r.ward()); f.setAddressDetail(r.addressDetail()); f.setPaymentMethod(r.paymentMethod()); f.setNote(r.note());
        Orders order = orders.placeOrder(p.getName(), f);
        return ResponseEntity.ok(Map.of("orderCode", order.getOrderCode(), "paymentMethod", r.paymentMethod()));
    }
    private Map<String,String> validate(Request r) {
        Map<String,String> e = new LinkedHashMap<>();
        if (r.paymentMethod() == null || !List.of("COD", "BANK_TRANSFER", "E_WALLET").contains(r.paymentMethod())) e.put("paymentMethod", "Phương thức thanh toán không hợp lệ");
        if (r.addressId() == null) {
            require(e,"receiverName",r.receiverName(),"Vui lòng nhập họ tên người nhận"); require(e,"phone",r.phone(),"Vui lòng nhập số điện thoại");
            if (r.phone() != null && !r.phone().isBlank() && !r.phone().trim().matches("^(0|\\+84)\\d{9,10}$")) e.put("phone","Số điện thoại không hợp lệ");
            require(e,"province",r.province(),"Vui lòng nhập tỉnh/thành phố"); require(e,"district",r.district(),"Vui lòng nhập quận/huyện"); require(e,"ward",r.ward(),"Vui lòng nhập phường/xã"); require(e,"addressDetail",r.addressDetail(),"Vui lòng nhập số nhà, tên đường");
        }
        return e;
    }
    private void require(Map<String,String> e,String f,String v,String message) { if(v == null || v.isBlank()) e.putIfAbsent(f,message); }
}
