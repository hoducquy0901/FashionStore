package com.fashionstore.service;

import com.fashionstore.repository.OrdersRepository;
import com.fashionstore.repository.ProductRepository;
import com.fashionstore.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdminStatisticsService {
    private static final List<String> ACTIVE_ORDER_STATUSES =
            List.of("PENDING", "CONFIRMED", "PACKING COMPLETE", "TROUBLESHOOTING");

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrdersRepository ordersRepository;

    public AdminStatisticsService(ProductRepository productRepository, UserRepository userRepository,
                                  OrdersRepository ordersRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.ordersRepository = ordersRepository;
    }

    @Transactional(readOnly = true)
    public StatisticsOverview getOverview(LocalDate from, LocalDate to) {
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay();
        BigDecimal revenue = ordersRepository.revenueBetween(start, end);

        List<String> dayLabels = new ArrayList<>();
        List<String> revenueValues = new ArrayList<>();
        for (Object[] row : ordersRepository.dailyRevenue(start, end)) {
            dayLabels.add(String.valueOf(row[0]));
            revenueValues.add(String.valueOf(row[1]));
        }

        List<String> productLabels = new ArrayList<>();
        List<String> productValues = new ArrayList<>();
        for (Object[] row : ordersRepository.bestSellingProducts(start, end, PageRequest.of(0, 8))) {
            productLabels.add(String.valueOf(row[0]));
            productValues.add(String.valueOf(row[1]));
        }

        return new StatisticsOverview(productRepository.count(), userRepository.count(),
                ordersRepository.countByOrderStatusIn(ACTIVE_ORDER_STATUSES),
                ordersRepository.countByOrderStatus("SHIPPED"),
                ordersRepository.countByOrderStatus("CANCELLED"),
                ordersRepository.countByOrderStatus("RETURNED"),
                revenue == null ? BigDecimal.ZERO : revenue, dayLabels, revenueValues, productLabels, productValues);
    }

    public record StatisticsOverview(long productCount, long userCount, long pendingCount, long completedCount,
                                     long cancelledCount, long returnedCount, BigDecimal revenue,
                                     List<String> dayLabels, List<String> revenueValues,
                                     List<String> bestProductLabels, List<String> bestProductValues) { }
}
