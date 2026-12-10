package com.vt.cms.viettelmock.service;

import com.vt.cms.order.application.service.BuyerOrderService;
import com.vt.cms.order.domain.enums.OrderTrackingStatus;
import com.vt.cms.tracking.application.service.TrackingService;
import com.vt.cms.viettelmock.dto.MockShipmentResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class OrderFulfillmentService {
  private static final int MAX_BATCH_SIZE = 50;

  private final JdbcTemplate jdbcTemplate;
  private final MockViettelPostService mockViettelPostService;
  private final TrackingService trackingService;
  private final BuyerOrderService buyerOrderService;

  @Transactional
  public void saveShippingAddress(Integer orderId, ShippingAddressRequest request) {
    if (orderId == null || orderId <= 0 || request == null)
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Thông tin địa chỉ giao hàng không hợp lệ");
    Integer exists =
        jdbcTemplate.query(
            "SELECT id FROM orders WHERE id = ? FOR UPDATE",
            rs -> rs.next() ? rs.getInt(1) : null,
            orderId);
    if (exists == null)
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng: " + orderId);
    String fullAddress =
        java.util.stream.Stream.of(
                request.addressDetail(), request.ward(), request.district(), request.province())
            .filter(value -> value != null && !value.isBlank())
            .map(String::trim)
            .collect(java.util.stream.Collectors.joining(", "));
    jdbcTemplate.update(
        """
        INSERT INTO shipping_address (order_id, receiver_name, receiver_phone, province, district, ward, address_detail, full_address, created_at, updated_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
        ON DUPLICATE KEY UPDATE receiver_name = VALUES(receiver_name), receiver_phone = VALUES(receiver_phone),
            province = VALUES(province), district = VALUES(district), ward = VALUES(ward),
            address_detail = VALUES(address_detail), full_address = VALUES(full_address), updated_at = NOW()
        """,
        orderId,
        request.receiverName().trim(),
        request.receiverPhone().trim(),
        request.province(),
        request.district(),
        request.ward(),
        request.addressDetail().trim(),
        fullAddress);
  }

  @Transactional
  public MockShipmentResponse updateShipmentStatus(String orderNumber, Integer nextStatus) {
    MockShipmentResponse shipment = mockViettelPostService.get(orderNumber);
    Integer current = shipment.status();
    boolean validTransition =
        (current == 100 && nextStatus != null && nextStatus == 200)
            || (current == 200 && nextStatus != null && nextStatus == 500)
            || (current == 500 && nextStatus != null && nextStatus == 501);
    if (!validTransition) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Chỉ cho phép chuyển trạng thái 100->200, 200->500 hoặc 500->501; hiện tại=" + current);
    }

    Integer orderId;
    try {
      orderId = Integer.valueOf(shipment.orderReference());
    } catch (NumberFormatException ex) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "orderReference không phải mã đơn CMS");
    }
    // Shipment state and CMS order/tracking state share the same database transaction.
    MockShipmentResponse updatedShipment =
        mockViettelPostService.updateStatus(orderNumber, nextStatus);
    if (nextStatus == 200) {
      // 1. INSERT bản ghi mới vào viettelpost_mock_shipment
      mockViettelPostService.insertStatus(orderNumber, 200);
      // 2. UPDATE orders: chỉ thay đổi order_status
      // Các thông tin khác giữ nguyên
      //      int changed =
      //          jdbcTemplate.update(
      //              """
      //              UPDATE orders
      //              SET order_status = 'PREPARING'
      //              WHERE id = ?
      //                AND tracking_number = ?
      //              """,
      //              orderId,
      //              orderNumber);
      //
      //      if (changed == 0) {
      //        throw new ResponseStatusException(
      //            HttpStatus.CONFLICT, "Không tìm thấy đơn hàng hoặc mã vận đơn không khớp");
      //      }

      // 3. Ghi lịch sử order_tracking
      //      trackingService.createtracking(List.of(orderId), OrderTrackingStatus.S200);

      // 4. Ghi lịch sử action_log

      // Lấy bản ghi shipment mới nhất (status = 200)
      updatedShipment = mockViettelPostService.get(orderNumber);
    } else if (nextStatus == 500) {
      mockViettelPostService.insertStatus(orderNumber, 500);
      updatedShipment = mockViettelPostService.get(orderNumber);
      //      int changed =
      //          jdbcTemplate.update(
      //              """
      //               UPDATE orders
      //              SET order_status = 'SHIPPING'
      //              WHERE id = ?
      //                AND tracking_number = ?
      //              """,
      //              orderId,
      //              orderNumber);
      //      if (changed == 0)
      //        throw new ResponseStatusException(
      //            HttpStatus.CONFLICT,
      //            "Đơn chưa được ViettelPost tiếp nhận (200) hoặc không khớp mã vận đơn");
      //      trackingService.createtracking(List.of(orderId), OrderTrackingStatus.S500);
    } else {
      int changed =
          jdbcTemplate.update(
              """
                 UPDATE orders
              SET order_status = 'DELIVERED'
              WHERE id = ?
                AND tracking_number = ?
              """,
              orderId,
              orderNumber);
      if (changed == 0)
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "Đơn chưa ở trạng thái đang giao hoặc không khớp mã vận đơn");
      trackingService.createtracking(List.of(orderId), OrderTrackingStatus.S501);
    }
    return updatedShipment;
  }

  public record PrepareOrdersRequest(List<Integer> orderIds, String warehouseCode) {}

  public record PrepareOrderResult(Integer orderId, String trackingNumber, Integer carrierStatus) {}

  public record ShippingAddressRequest(
      @NotBlank @Size(max = 150) String receiverName,
      @NotBlank @Size(max = 30) String receiverPhone,
      @Size(max = 120) String province,
      @Size(max = 120) String district,
      @Size(max = 120) String ward,
      @NotBlank @Size(max = 500) String addressDetail) {}
}
