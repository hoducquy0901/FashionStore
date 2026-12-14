package com.fashionstore.api;

import com.fashionstore.api.ApiDtos.*;
import com.fashionstore.entity.Orders;
import com.fashionstore.entity.Payment;
import com.fashionstore.exception.OrderException;
import com.fashionstore.service.OrderManagementService;
import com.fashionstore.service.OrderService;
import com.fashionstore.service.OrderService.OrderView;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/orders")
public class OrderApiController {
    public record CancelRequest(String reason) {}
    private final OrderService orders; private final OrderManagementService management;
    @Value("${shop.bank.name:Vietcombank}") private String bankName;
    @Value("${shop.bank.account:0123456789}") private String bankAccount;
    @Value("${shop.bank.owner:NGUYEN VAN A}") private String bankOwner;
    public OrderApiController(OrderService orders, OrderManagementService management) { this.orders = orders; this.management = management; }
    @GetMapping public List<OrderRow> list(Principal p) {
        return orders.getOrders(p.getName()).stream().map(o -> new OrderRow(o.getOrderCode(), o.getCreatedAtText(), o.getOrderStatus(), o.getFinalAmount())).toList();
    }
    @GetMapping("/{code}") public OrderDetail detail(@PathVariable String code, Principal p) {
        OrderView v;
        try { v = orders.getOrderView(p.getName(), code); }
        catch (OrderException e) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"); }
        Orders o = v.getOrder(); Payment payment = v.getPayment();
        return new OrderDetail(o.getOrderCode(), o.getOrderStatus(), o.getCreatedAtText(), o.getTotalAmount(), o.getShippingFee(), o.getFinalAmount(),
                v.getAddress() == null ? null : ApiMapper.address(v.getAddress()),
                payment == null ? null : new ApiDtos.Payment(payment.getPaymentMethod(), payment.getPaymentStatus(), payment.getAmount(), payment.getPaidAtText()),
                v.getDetails().stream().map(d -> new OrderLine(d.getOrderDetailId(), d.getVariant().getProduct().getProductId(), d.getVariant().getProduct().getProductName(), d.getVariant().getColor() == null ? null : d.getVariant().getColor().getColorName(), d.getVariant().getSize() == null ? null : d.getVariant().getSize().getSizeName(), d.getUnitPrice(), d.getQuantity(), d.getSubTotal())).toList(),
                new Bank(bankName, bankAccount, bankOwner));
    }
    @PostMapping("/{code}/cancel") public Map<String,String> cancel(@PathVariable String code, @RequestBody CancelRequest req, Principal p) {
        management.customerCancel(p.getName(), code, req.reason()); return Map.of("message", "Đã hủy đơn hàng");
    }
}
