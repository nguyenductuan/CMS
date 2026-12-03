package com.vt.cms.viettelmock.service;

import com.vt.cms.order.domain.enums.OrderStatus;
import com.vt.cms.viettelmock.dto.MockCreateShipmentRequest;
import com.vt.cms.viettelmock.dto.MockShipmentResponse;
import com.vt.cms.viettelmock.client.ViettelPostMockClient;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderFulfillmentService {
    private final JdbcTemplate jdbcTemplate;
    private final MockViettelPostService mockViettelPostService;
    private final ViettelPostMockClient viettelPostMockClient;

    public record PrepareOrdersRequest(List<Integer> orderIds, String warehouseCode) {}
    public record PrepareOrderResult(Integer orderId, String trackingNumber, Integer carrierStatus) {}

    @Transactional
    public List<PrepareOrderResult> prepare(PrepareOrdersRequest request) {
        if (request == null || request.orderIds() == null || request.orderIds().isEmpty()
                || request.warehouseCode() == null || request.warehouseCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderIds và warehouseCode là bắt buộc");
        }

        return request.orderIds().stream().distinct().map(orderId -> {
            var rows = jdbcTemplate.query("""
                SELECT o.id, o.total_payment, o.total_weight, o.order_status,
                       sa.receiver_name, sa.receiver_phone, sa.full_address
                  FROM orders o
                  JOIN shipping_address sa ON sa.order_id = o.id
                 WHERE o.id = ?
                """, (rs, rowNum) -> new Object[] {
                    rs.getInt("id"), rs.getBigDecimal("total_payment"),
                    rs.getObject("total_weight", Integer.class), rs.getString("order_status"),
                    rs.getString("receiver_name"), rs.getString("receiver_phone"),
                    rs.getString("full_address")
                }, orderId);

            if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hoặc địa chỉ giao hàng: " + orderId);
            Object[] row = rows.get(0);
            String currentStatus = (String) row[3];
            if (!OrderStatus.WAIT_SHIPPING.name().equals(currentStatus)
                    && !OrderStatus.WAIT_SHIPPING.getCode().equals(currentStatus)
                    && !OrderStatus.PREPARING.name().equals(currentStatus)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn không ở trạng thái chờ chuẩn bị: " + orderId);
            }

            MockShipmentResponse shipment = viettelPostMockClient.createShipment(new MockCreateShipmentRequest(
                    String.valueOf(orderId), (String) row[4], (String) row[5], (String) row[6],
                    row[1] == null ? 0L : ((java.math.BigDecimal) row[1]).longValue(), (Integer) row[2]));

            jdbcTemplate.update("""
                UPDATE orders
                   SET order_status = ?, warehouse_code = ?, shipping_provider = 'VIETTELPOST',
                       tracking_number = ?, shipping_status_code = '100'
                 WHERE id = ?
                """, OrderStatus.PREPARING.name(), request.warehouseCode(), shipment.orderNumber(), orderId);
            insertTracking(orderId, "S008", "Nhà bán chuẩn bị hàng thành công, đã tạo vận đơn ViettelPost");
            return new PrepareOrderResult(orderId, shipment.orderNumber(), shipment.status());
        }).toList();
    }

    @Transactional
    public MockShipmentResponse updateShipmentStatus(String orderNumber, Integer nextStatus) {
        MockShipmentResponse shipment = mockViettelPostService.get(orderNumber);
        Integer current = shipment.status();
        if (!((current == 200 && nextStatus == 500) || (current == 500 && nextStatus == 501))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Chỉ cho phép chuyển trạng thái 200->500 hoặc 500->501; hiện tại=" + current);
        }

        Integer orderId;
        try { orderId = Integer.valueOf(shipment.orderReference()); }
        catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderReference không phải mã đơn CMS");
        }

        if (nextStatus == 500) {
            int changed = jdbcTemplate.update("""
                UPDATE orders SET order_status = 'SHIPPING', shipping_status_code = '500',
                       shipped_at = COALESCE(shipped_at, NOW())
                 WHERE id = ? AND order_status IN ('PREPARING', 'WAITING_FOR_DELIVERY')
                """, orderId);
            if (changed == 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn không ở trạng thái chờ bàn giao");
            insertTracking(orderId, "S500", "ViettelPost bắt đầu giao hàng");
        } else {
            int changed = jdbcTemplate.update("""
                UPDATE orders SET order_status = 'DELIVERED', shipping_status_code = '501',
                       carrier_delivered_at = NOW()
                 WHERE id = ? AND order_status = 'SHIPPING'
                """, orderId);
            if (changed == 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn chưa ở trạng thái đang giao");
            insertTracking(orderId, "S501", "ViettelPost giao hàng thành công");
        }
        return mockViettelPostService.updateStatus(orderNumber, nextStatus);
    }

    private void insertTracking(Integer orderId, String status, String message) {
        jdbcTemplate.update("""
            INSERT INTO order_tracking (order_id, order_tracking_status, buyer_msg, created_at)
            VALUES (?, ?, ?, NOW())
            """, orderId, status, message);
    }
}
