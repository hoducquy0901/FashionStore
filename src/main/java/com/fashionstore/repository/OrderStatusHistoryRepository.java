package com.fashionstore.repository;

import com.fashionstore.entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Integer> {
    List<OrderStatusHistory> findByOrderIdOrderByHistoryIdAsc(Integer orderId);

    List<OrderStatusHistory> findByStatusAndNoteContainingAndCreateAtGreaterThanEqualAndCreateAtLessThanOrderByHistoryIdAsc(
            String status, String note, LocalDateTime start, LocalDateTime end);
}
