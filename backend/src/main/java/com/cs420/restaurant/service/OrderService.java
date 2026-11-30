package com.cs420.restaurant.service;

import com.cs420.restaurant.common.BusinessException;
import com.cs420.restaurant.common.ErrorCode;
import com.cs420.restaurant.common.TimeUtil;
import com.cs420.restaurant.domain.entity.DiningTable;
import com.cs420.restaurant.domain.entity.MenuItem;
import com.cs420.restaurant.domain.entity.Order;
import com.cs420.restaurant.domain.entity.OrderItem;
import com.cs420.restaurant.domain.enums.OrderStatus;
import com.cs420.restaurant.domain.enums.TableStatus;
import com.cs420.restaurant.dto.request.AddItemsRequest;
import com.cs420.restaurant.dto.request.CreateOrderRequest;
import com.cs420.restaurant.dto.request.OrderItemRequest;
import com.cs420.restaurant.dto.request.PayOrderRequest;
import com.cs420.restaurant.dto.response.OrderResponse;
import com.cs420.restaurant.mapper.OrderMapper;
import com.cs420.restaurant.realtime.EventType;
import com.cs420.restaurant.realtime.OrderChangedEvent;
import com.cs420.restaurant.realtime.TableStatusChangedEvent;
import com.cs420.restaurant.repository.DiningTableRepository;
import com.cs420.restaurant.repository.MenuItemRepository;
import com.cs420.restaurant.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Nghiệp vụ order. Mỗi thao tác ghi nằm trọn trong 1 transaction; sự kiện realtime chỉ phát sau commit. */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final DiningTableRepository tableRepository;
    private final MenuItemRepository menuItemRepository;
    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher events;

    /**
     * Mở order cho bàn trống. Thứ tự kiểm tra: bàn tồn tại (404) → khóa dòng bàn →
     * bàn AVAILABLE (409 TABLE_OCCUPIED) → từng món tồn tại (404) và còn bán (400).
     */
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest req) {
        DiningTable table = tableRepository.findByIdForUpdate(req.tableId())
                .orElseThrow(() -> BusinessException.notFound("Không tìm thấy bàn " + req.tableId()));

        if (table.getStatus() != TableStatus.AVAILABLE) {
            throw new BusinessException(ErrorCode.TABLE_OCCUPIED, table.getName() + " đang có khách");
        }

        List<OrderItem> newItems = buildItems(req.items(), TimeUtil.now());

        Order order = new Order();
        order.setTable(table);
        order.setWaiterName(req.waiterName().trim());
        order.setNote(nullToEmpty(req.note()));
        order.setStatus(OrderStatus.OPEN);
        order.setCreatedAt(newItems.get(0).getCreatedAt());
        newItems.forEach(order::addItem);
        order.setTotal(sumLineTotals(newItems));

        orderRepository.saveAndFlush(order);                          // INSERT → có id
        order.setOrderCode(String.format("OD-%04d", order.getId()));  // gán mã sau khi insert
        table.setStatus(TableStatus.OCCUPIED);

        events.publishEvent(new OrderChangedEvent(EventType.ORDER_CREATED, order.getId(),
                order.getOrderCode(), table.getName()));
        events.publishEvent(new TableStatusChangedEvent(table.getId(), table.getName(), TableStatus.OCCUPIED));

        log.info("[ORDER] Mở {} cho {} – {} món, {} đ", order.getOrderCode(), table.getName(),
                newItems.size(), order.getTotal());
        return OrderMapper.toResponse(order);
    }

    /** Thêm món vào order OPEN. Mỗi lần thêm tạo dòng mới (không gộp), rồi tính lại total. */
    @Transactional
    public OrderResponse addItems(Integer orderId, AddItemsRequest req) {
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> BusinessException.notFound("Không tìm thấy order " + orderId));

        if (order.getStatus() != OrderStatus.OPEN) {
            throw new BusinessException(ErrorCode.ORDER_NOT_OPEN, "Order " + order.getOrderCode() + " đã đóng");
        }

        List<OrderItem> newItems = buildItems(req.items(), TimeUtil.now());
        newItems.forEach(order::addItem);
        order.setTotal(sumLineTotals(order.getItems()));
        orderRepository.flush();                                      // INSERT các dòng mới → có id

        events.publishEvent(new OrderChangedEvent(EventType.ORDER_ITEMS_ADDED, order.getId(),
                order.getOrderCode(), order.getTable().getName()));

        log.info("[ORDER] Thêm {} món vào {} – total {} đ", newItems.size(), order.getOrderCode(), order.getTotal());
        return OrderMapper.toResponse(order);
    }

    /**
     * Thanh toán: khóa dòng order → đã PAID thì 409 → ghi PAID, paidAt, paymentMethod → bàn về AVAILABLE.
     * Tất cả trong 1 transaction; ORDER_PAID + TABLE_STATUS_CHANGED phát sau commit.
     */
    @Transactional
    public OrderResponse payOrder(Integer orderId, PayOrderRequest req) {
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> BusinessException.notFound("Không tìm thấy order " + orderId));

        if (order.getStatus() == OrderStatus.PAID) {
            throw new BusinessException(ErrorCode.ORDER_ALREADY_PAID,
                    "Order " + order.getOrderCode() + " đã được thanh toán");
        }

        // Khóa cả dòng bàn để không chen ngang với 1 lượt mở order khác trên cùng bàn
        DiningTable table = tableRepository.findByIdForUpdate(order.getTable().getId())
                .orElseThrow(() -> BusinessException.notFound("Không tìm thấy bàn " + order.getTable().getId()));

        order.setStatus(OrderStatus.PAID);
        order.setPaymentMethod(req.paymentMethod());
        order.setPaidAt(TimeUtil.now());
        table.setStatus(TableStatus.AVAILABLE);

        events.publishEvent(new OrderChangedEvent(EventType.ORDER_PAID, order.getId(),
                order.getOrderCode(), table.getName()));
        events.publishEvent(new TableStatusChangedEvent(table.getId(), table.getName(), TableStatus.AVAILABLE));

        log.info("[ORDER] Thanh toán {} ({}) – {} đ, {}", order.getOrderCode(), table.getName(),
                order.getTotal(), req.paymentMethod());
        return OrderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Integer orderId) {
        return orderRepository.findDetailById(orderId)
                .map(OrderMapper::toResponse)
                .orElseThrow(() -> BusinessException.notFound("Không tìm thấy order " + orderId));
    }

    /** Danh sách order theo trạng thái (null = tất cả), sắp createdAt tăng dần. */
    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders(OrderStatus status) {
        List<Order> orders = status == null
                ? orderRepository.findAllDetail()
                : orderRepository.findDetailByStatus(status);
        return orders.stream().map(OrderMapper::toResponse).toList();
    }

    // ---------- helpers ----------

    /**
     * Kiểm tra từng món theo thứ tự trong request (không có → 404, hết → 400)
     * rồi tạo dòng OrderItem, chụp lại tên + giá tại thời điểm gọi.
     */
    private List<OrderItem> buildItems(List<OrderItemRequest> requested, LocalDateTime now) {
        List<Integer> ids = requested.stream().map(OrderItemRequest::menuItemId).distinct().toList();
        Map<Integer, MenuItem> menu = menuItemRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(MenuItem::getId, Function.identity()));

        return requested.stream().map(r -> {
            MenuItem m = menu.get(r.menuItemId());
            if (m == null) {
                throw BusinessException.notFound("Không tìm thấy món " + r.menuItemId());
            }
            if (!Boolean.TRUE.equals(m.getAvailable())) {
                throw new BusinessException(ErrorCode.MENU_ITEM_UNAVAILABLE, "Món " + m.getName() + " đã hết");
            }
            OrderItem item = new OrderItem();
            item.setMenuItem(m);
            item.setItemName(m.getName());
            item.setUnitPrice(m.getPrice());
            item.setQuantity(r.quantity());
            item.setNote(nullToEmpty(r.note()));
            item.setCreatedAt(now);
            return item;
        }).toList();
    }

    private static long sumLineTotals(List<OrderItem> items) {
        return items.stream().mapToLong(OrderItem::getLineTotal).sum();
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
