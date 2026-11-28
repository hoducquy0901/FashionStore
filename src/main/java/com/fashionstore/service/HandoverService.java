package com.fashionstore.service;

import com.fashionstore.entity.Address;
import com.fashionstore.entity.OrderDetail;
import com.fashionstore.entity.OrderStatusHistory;
import com.fashionstore.entity.Orders;
import com.fashionstore.entity.Payment;
import com.fashionstore.exception.OrderException;
import com.fashionstore.repository.AddressRepository;
import com.fashionstore.repository.OrderDetailRepository;
import com.fashionstore.repository.OrderStatusHistoryRepository;
import com.fashionstore.repository.OrdersRepository;
import com.fashionstore.repository.PaymentRepository;
import com.fashionstore.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class HandoverService {
    public static final int MAX_ORDERS_PER_BATCH = 50;
    private static final String SHIPPED = "SHIPPED";
    private static final String BATCH_PREFIX = "BATCH=";
    private static final String CLOSED_MARKER = "|CLOSED=1";
    private static final DateTimeFormatter BATCH_DATE = DateTimeFormatter.BASIC_ISO_DATE;
    private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Pattern BATCH_PATTERN = Pattern.compile("BATCH=(HO\\d{12})");
    private static final ReentrantLock BATCH_LOCK = new ReentrantLock(true);

    private final OrdersRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final OrderDetailRepository detailRepository;
    private final PaymentRepository paymentRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final OrderManagementService orderManagementService;

    public HandoverService(OrdersRepository orderRepository, OrderStatusHistoryRepository historyRepository,
            OrderDetailRepository detailRepository, PaymentRepository paymentRepository,
            AddressRepository addressRepository, UserRepository userRepository,
            OrderManagementService orderManagementService) {
        this.orderRepository = orderRepository;
        this.historyRepository = historyRepository;
        this.detailRepository = detailRepository;
        this.paymentRepository = paymentRepository;
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.orderManagementService = orderManagementService;
    }

    @Transactional(readOnly = true)
    public HandoverPage getToday() {
        return pageFor(LocalDate.now());
    }

    @Transactional
    public ScanResult scanOrder(String rawOrderCode, Integer actorId) {
        acquireBatchLockUntilTransactionEnds();
        String orderCode = rawOrderCode == null ? "" : rawOrderCode.trim();
        if (orderCode.isEmpty()) {
            throw new OrderException("Vui lòng quét hoặc nhập mã đơn hàng");
        }

        LocalDate today = LocalDate.now();
        BatchState batch = currentBatch(today);
        if (batch.orderEvents.size() >= MAX_ORDERS_PER_BATCH) {
            throw new OrderException("Đợt " + batch.code + " đã đủ 50 đơn. Vui lòng hoàn thành đợt trước.");
        }

        Orders order = orderRepository.lockByOrderCode(orderCode)
                .orElseThrow(() -> new OrderException("Không tìm thấy đơn " + orderCode));
        if (!"PACKING COMPLETE".equals(order.getOrderStatus())) {
            throw new OrderException("Đơn " + orderCode + " chưa ở trạng thái Đơn đã đóng hoặc đã được bàn giao");
        }

        orderManagementService.changeStatus(orderCode, SHIPPED, actorId, BATCH_PREFIX + batch.code);
        return new ScanResult(orderCode, batch.code, batch.orderEvents.size() + 1,
                MAX_ORDERS_PER_BATCH - batch.orderEvents.size() - 1);
    }

    @Transactional
    public CompleteResult completeCurrentBatch(Integer actorId) {
        acquireBatchLockUntilTransactionEnds();
        LocalDate today = LocalDate.now();
        TreeMap<Integer, List<OrderStatusHistory>> grouped = groupByBatch(eventsForDate(today), today);
        if (grouped.isEmpty()) {
            throw new OrderException("Đợt bàn giao hiện tại chưa có đơn hàng");
        }
        Map.Entry<Integer, List<OrderStatusHistory>> latest = grouped.lastEntry();
        BatchState batch = new BatchState(formatBatchCode(today, latest.getKey()), latest.getKey(),
                latest.getValue(), latest.getValue().stream()
                        .allMatch(event -> event.getNote() != null && event.getNote().contains(CLOSED_MARKER)));
        if (batch.orderEvents.isEmpty()) {
            throw new OrderException("Đợt bàn giao hiện tại chưa có đơn hàng");
        }
        if (batch.closed) {
            throw new OrderException("Đợt bàn giao này đã hoàn thành");
        }

        for (OrderStatusHistory event : batch.orderEvents) {
            String note = event.getNote() == null ? "" : event.getNote();
            if (!note.contains(CLOSED_MARKER)) {
                event.setNote(note + CLOSED_MARKER + "|BY=" + actorId);
            }
        }
        historyRepository.saveAll(batch.orderEvents);

        String nextCode = formatBatchCode(today, batch.suffix + 1);
        return new CompleteResult(batch.code, nextCode, batch.orderEvents.size());
    }

    @Transactional(readOnly = true)
    public List<HandoverBatch> getBatches(LocalDate date) {
        return pageFor(date).getBatches();
    }

    private HandoverPage pageFor(LocalDate date) {
        List<OrderStatusHistory> events = eventsForDate(date);
        TreeMap<Integer, List<OrderStatusHistory>> grouped = groupByBatch(events, date);
        BatchState current = currentBatch(date, grouped);

        List<HandoverBatch> batches = new ArrayList<>();
        for (Map.Entry<Integer, List<OrderStatusHistory>> entry : grouped.entrySet()) {
            String batchCode = formatBatchCode(date, entry.getKey());
            List<HandoverOrder> orders = entry.getValue().stream()
                    .sorted(Comparator.comparing(OrderStatusHistory::getHistoryId))
                    .map(this::toOrderView)
                    .toList();
            boolean closed = entry.getValue().stream()
                    .allMatch(event -> event.getNote() != null && event.getNote().contains(CLOSED_MARKER));
            batches.add(new HandoverBatch(batchCode, closed, orders));
        }

        return new HandoverPage(date, current.code, current.orderEvents.size(), MAX_ORDERS_PER_BATCH,
                current.orderEvents.size() >= MAX_ORDERS_PER_BATCH, batches);
    }

    private BatchState currentBatch(LocalDate date) {
        return currentBatch(date, groupByBatch(eventsForDate(date), date));
    }

    private BatchState currentBatch(LocalDate date, TreeMap<Integer, List<OrderStatusHistory>> grouped) {
        if (grouped.isEmpty()) {
            return new BatchState(formatBatchCode(date, 1), 1, List.of(), false);
        }
        Map.Entry<Integer, List<OrderStatusHistory>> latest = grouped.lastEntry();
        int suffix = latest.getKey();
        List<OrderStatusHistory> events = latest.getValue();
        boolean closed = events.stream()
                .allMatch(event -> event.getNote() != null && event.getNote().contains(CLOSED_MARKER));
        if (closed) {
            int next = suffix + 1;
            return new BatchState(formatBatchCode(date, next), next, List.of(), false);
        }
        return new BatchState(formatBatchCode(date, suffix), suffix, events, false);
    }

    private List<OrderStatusHistory> eventsForDate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return historyRepository.findByStatusAndNoteContainingAndCreateAtGreaterThanEqualAndCreateAtLessThanOrderByHistoryIdAsc(
                SHIPPED, BATCH_PREFIX + "HO" + date.format(BATCH_DATE), start, end);
    }

    private TreeMap<Integer, List<OrderStatusHistory>> groupByBatch(List<OrderStatusHistory> events, LocalDate date) {
        TreeMap<Integer, List<OrderStatusHistory>> grouped = new TreeMap<>();
        String expectedDatePrefix = "HO" + date.format(BATCH_DATE);
        for (OrderStatusHistory event : events) {
            Matcher matcher = BATCH_PATTERN.matcher(event.getNote() == null ? "" : event.getNote());
            if (!matcher.find() || !matcher.group(1).startsWith(expectedDatePrefix)) {
                continue;
            }
            int suffix;
            try {
                suffix = Integer.parseInt(matcher.group(1).substring(matcher.group(1).length() - 4));
            } catch (NumberFormatException ignored) {
                continue;
            }
            grouped.computeIfAbsent(suffix, key -> new ArrayList<>()).add(event);
        }
        return grouped;
    }

    private String formatBatchCode(LocalDate date, int suffix) {
        if (suffix < 1 || suffix > 9999) {
            throw new OrderException("Đã vượt giới hạn mã đợt bàn giao trong ngày");
        }
        return "HO" + date.format(BATCH_DATE) + String.format("%04d", suffix);
    }

    private HandoverOrder toOrderView(OrderStatusHistory event) {
        Orders order = orderRepository.findById(event.getOrderId())
                .orElseThrow(() -> new OrderException("Không tìm thấy đơn trong lịch sử bàn giao"));
        Address address = addressRepository.findById(order.getAddressId()).orElse(null);
        Payment payment = paymentRepository.findFirstByOrderIdOrderByPaymentIdDesc(order.getOrderId()).orElse(null);
        String customerName = userRepository.findById(order.getUserId()).map(user -> user.getFullName()).orElse("");
        String addressText = address == null ? "" : java.util.stream.Stream.of(address.getAddressDetail(),
                address.getWard(), address.getDistrict(), address.getProvince())
                .filter(value -> value != null && !value.isBlank()).map(String::trim)
                .reduce((left, right) -> left + ", " + right).orElse("");
        String phone = address == null ? "" : nonBlank(address.getPhone());
        String receiver = address == null ? customerName : nonBlank(address.getReceiverName());
        String itemText = detailRepository.findDetailedByOrderId(order.getOrderId()).stream()
                .map(this::formatLine)
                .reduce((left, right) -> left + "\n" + right).orElse("");
        String paymentMethod = payment == null ? "" : payment.getPaymentMethod();
        Matcher matcher = BATCH_PATTERN.matcher(event.getNote() == null ? "" : event.getNote());
        String batchCode = matcher.find() ? matcher.group(1) : "";
        return new HandoverOrder(batchCode, order.getOrderCode(), event.getCreateAt(),
                event.getCreateAt() == null ? "" : event.getCreateAt().format(DISPLAY_TIME), receiver,
                customerName, phone, addressText, itemText, paymentMethod, order.getFinalAmount());
    }

    private String formatLine(OrderDetail detail) {
        String sku = detail.getVariant().getSku() == null ? "" : detail.getVariant().getSku();
        String name = detail.getVariant().getProduct().getProductName();
        return name + " (" + sku + ") x" + detail.getQuantity();
    }

    private String nonBlank(String value) {
        return value == null ? "" : value.trim();
    }

    private void acquireBatchLockUntilTransactionEnds() {
        BATCH_LOCK.lock();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    BATCH_LOCK.unlock();
                }
            });
        } else {
            BATCH_LOCK.unlock();
            throw new IllegalStateException("Thao tác bàn giao cần transaction đang hoạt động");
        }
    }

    @Getter
    @AllArgsConstructor
    private static class BatchState {
        private final String code;
        private final int suffix;
        private final List<OrderStatusHistory> orderEvents;
        private final boolean closed;
    }

    @Getter
    @AllArgsConstructor
    public static class HandoverPage {
        private final LocalDate date;
        private final String activeBatchCode;
        private final int activeBatchCount;
        private final int batchLimit;
        private final boolean batchFull;
        private final List<HandoverBatch> batches;
    }

    @Getter
    @AllArgsConstructor
    public static class HandoverBatch {
        private final String batchCode;
        private final boolean completed;
        private final List<HandoverOrder> orders;
    }

    @Getter
    @AllArgsConstructor
    public static class HandoverOrder {
        private final String batchNote;
        private final String orderCode;
        private final LocalDateTime handedOverAt;
        private final String handedOverAtText;
        private final String receiverName;
        private final String customerName;
        private final String phone;
        private final String address;
        private final String items;
        private final String paymentMethod;
        private final BigDecimal amount;
    }

    @Getter
    @AllArgsConstructor
    public static class ScanResult {
        private final String orderCode;
        private final String batchCode;
        private final int batchPosition;
        private final int remainingSlots;
    }

    @Getter
    @AllArgsConstructor
    public static class CompleteResult {
        private final String batchCode;
        private final String nextBatchCode;
        private final int orderCount;
    }
}
