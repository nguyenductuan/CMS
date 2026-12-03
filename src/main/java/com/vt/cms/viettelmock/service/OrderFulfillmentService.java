package com.vt.cms.viettelmock.service;

import com.vt.cms.order.domain.enums.OrderStatus;
import com.vt.cms.order.domain.enums.OrderTrackingStatus;
import com.vt.cms.tracking.application.service.TrackingService;
import com.vt.cms.viettelmock.dto.MockCreateShipmentRequest;
import com.vt.cms.viettelmock.dto.MockShipmentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderFulfillmentService {
    private static final int MAX_BATCH_SIZE = 50;

    private final JdbcTemplate jdbcTemplate;
    private final MockViettelPostService mockViettelPostService;
    private final TrackingService trackingService;

    public record PrepareOrdersRequest(List<Integer> orderIds, String warehouseCode) {}
    public record PrepareOrderResult(Integer orderId, String trackingNumber, Integer carrierStatus) {}
    public record ShippingAddressRequest(@NotBlank @Size(max = 150) String receiverName, @NotBlank @Size(max = 30) String receiverPhone, @Size(max = 120) String province, @Size(max = 120) String district, @Size(max = 120) String ward, @NotBlank @Size(max = 500) String addressDetail) {}

    @Transactional
    public void saveShippingAddress(Integer orderId, ShippingAddressRequest request) {
        if (orderId == null || orderId <= 0 || request == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thông tin địa chỉ giao hàng không hợp lệ");
        Integer exists = jdbcTemplate.query("SELECT id FROM orders WHERE id = ? FOR UPDATE",
                rs -> rs.next() ? rs.getInt(1) : null, orderId);
        if (exists == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng: " + orderId);
        String fullAddress = java.util.stream.Stream.of(request.addressDetail(), request.ward(), request.district(), request.province())
                .filter(value -> value != null && !value.isBlank()).map(String::trim)
                .collect(java.util.stream.Collectors.joining(", "));
        jdbcTemplate.update("""
                INSERT INTO shipping_address (order_id, receiver_name, receiver_phone, province, district, ward, address_detail, full_address, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
                ON DUPLICATE KEY UPDATE receiver_name = VALUES(receiver_name), receiver_phone = VALUES(receiver_phone),
                    province = VALUES(province), district = VALUES(district), ward = VALUES(ward),
                    address_detail = VALUES(address_detail), full_address = VALUES(full_address), updated_at = NOW()
                """, orderId, request.receiverName().trim(), request.receiverPhone().trim(), request.province(),
                request.district(), request.ward(), request.addressDetail().trim(), fullAddress);
    }

    @Transactional
    public List<PrepareOrderResult> prepare(PrepareOrdersRequest request) {
        if (request == null || request.orderIds() == null || request.orderIds().isEmpty()
                || request.orderIds().size() > MAX_BATCH_SIZE
                || request.orderIds().stream().anyMatch(id -> id == null || id <= 0)
                || request.warehouseCode() == null || request.warehouseCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "orderIds hợp lệ (tối đa 50 đơn) và warehouseCode là bắt buộc");
        }

        return request.orderIds().stream().distinct().map(orderId -> {
            var rows = jdbcTemplate.query("""
                SELECT o.id, o.total_payment, o.total_weight, o.order_status,
                       o.tracking_number, sa.receiver_name, sa.receiver_phone, sa.full_address
                  FROM orders o
                  JOIN shipping_address sa ON sa.order_id = o.id
                 WHERE o.id = ?
                 FOR UPDATE
                """, (rs, rowNum) -> new Object[] {
                    rs.getInt("id"), rs.getBigDecimal("total_payment"),
                    rs.getObject("total_weight", Integer.class), rs.getString("order_status"),
                    rs.getString("tracking_number"), rs.getString("receiver_name"),
                    rs.getString("receiver_phone"), rs.getString("full_address")
                }, orderId);

            if (rows.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy đơn hoặc địa chỉ giao hàng: " + orderId);
            }
            Object[] row = rows.get(0);
            String currentStatus = (String) row[3];

            // Retry an already prepared order without creating a second carrier shipment.
            if (OrderStatus.PREPARING.name().equals(currentStatus) && row[4] != null) {
                MockShipmentResponse existing = mockViettelPostService.get((String) row[4]);
                return new PrepareOrderResult(orderId, existing.orderNumber(), existing.status());
            }
            if (!OrderStatus.WAIT_SHIPPING.name().equals(currentStatus)
                    && !OrderStatus.WAIT_SHIPPING.getCode().equals(currentStatus)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Đơn không ở trạng thái chờ chuẩn bị: " + orderId);
            }

            BigDecimal payment = (BigDecimal) row[1];
            Integer weight = (Integer) row[2];
            MockShipmentResponse shipment = mockViettelPostService.create(new MockCreateShipmentRequest(
                    String.valueOf(orderId), (String) row[5], (String) row[6], (String) row[7],
                    payment == null ? 0L : payment.longValue(), weight));

            int changed = jdbcTemplate.update("""
                UPDATE orders
                   SET order_status = ?, warehouse_code = ?, shipping_provider = 'VIETTELPOST',
                       tracking_number = ?, shipping_status_code = '100'
                 WHERE id = ? AND order_status IN (?, ?)
                """, OrderStatus.PREPARING.name(), request.warehouseCode(), shipment.orderNumber(), orderId,
                    OrderStatus.WAIT_SHIPPING.name(), OrderStatus.WAIT_SHIPPING.getCode());
            if (changed == 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn đã được xử lý bởi yêu cầu khác: " + orderId);
            }
            trackingService.createtracking(List.of(orderId), OrderTrackingStatus.S008);
            return new PrepareOrderResult(orderId, shipment.orderNumber(), shipment.status());
        }).toList();
    }

    @Transactional
    public MockShipmentResponse updateShipmentStatus(String orderNumber, Integer nextStatus) {
        MockShipmentResponse shipment = mockViettelPostService.get(orderNumber);
        Integer current = shipment.status();
        boolean validTransition = (current == 100 && nextStatus != null && nextStatus == 200)
                || (current == 200 && nextStatus != null && nextStatus == 500)
                || (current == 500 && nextStatus != null && nextStatus == 501);
        if (!validTransition) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Chỉ cho phép chuyển trạng thái 100->200, 200->500 hoặc 500->501; hiện tại=" + current);
        }

        Integer orderId;
        try {
            orderId = Integer.valueOf(shipment.orderReference());
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderReference không phải mã đơn CMS");
        }

        // Shipment state and CMS order/tracking state share the same database transaction.
        MockShipmentResponse updatedShipment = mockViettelPostService.updateStatus(orderNumber, nextStatus);
        if (nextStatus == 200) {
            int changed = jdbcTemplate.update("""
                    UPDATE orders SET shipping_status_code = '200'
                     WHERE id = ? AND tracking_number = ? AND order_status = 'PREPARING'
                    """, orderId, orderNumber);
            if (changed == 0) throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Đơn chưa ở trạng thái chuẩn bị hoặc không khớp mã vận đơn");
            trackingService.createtracking(List.of(orderId), OrderTrackingStatus.S200);
        } else if (nextStatus == 500) {
            int changed = jdbcTemplate.update("""
                    UPDATE orders SET order_status = 'SHIPPING', shipping_status_code = '500',
                           shipped_at = COALESCE(shipped_at, NOW())
                     WHERE id = ? AND tracking_number = ? AND order_status = 'PREPARING'
                       AND shipping_status_code = '200'
                    """, orderId, orderNumber);
            if (changed == 0) throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Đơn chưa được ViettelPost tiếp nhận (200) hoặc không khớp mã vận đơn");
            trackingService.createtracking(List.of(orderId), OrderTrackingStatus.S500);
        } else {
            int changed = jdbcTemplate.update("""
                    UPDATE orders SET order_status = 'DELIVERED', shipping_status_code = '501',
                           carrier_delivered_at = NOW()
                     WHERE id = ? AND tracking_number = ? AND order_status = 'SHIPPING'
                       AND shipping_status_code = '500'
                    """, orderId, orderNumber);
            if (changed == 0) throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Đơn chưa ở trạng thái đang giao hoặc không khớp mã vận đơn");
            trackingService.createtracking(List.of(orderId), OrderTrackingStatus.S501);
        }
        return updatedShipment;
    }
}