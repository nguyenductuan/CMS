package com.vt.cms.viettelmock.service;

import com.vt.cms.viettelmock.client.ViettelPostMockClient;
import com.vt.cms.viettelmock.dto.MockCreateShipmentRequest;
import com.vt.cms.viettelmock.dto.MockShipmentResponse;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class MockViettelPostService {
  private final JdbcTemplate jdbcTemplate;
  private final ViettelPostMockClient viettelPostMockClient;

  @Transactional
  public MockShipmentResponse create(MockCreateShipmentRequest request) {
    if (request == null || request.orderReference() == null || request.orderReference().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderReference là bắt buộc");
    }
    List<MockShipmentResponse> existing =
        jdbcTemplate.query(
            """
            SELECT * FROM viettelpost_mock_shipment WHERE order_reference = ?
            """,
            this::mapShipment,
            request.orderReference());
    if (!existing.isEmpty()) return existing.get(0);

    String number =
        "VT-MOCK-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    try {
      jdbcTemplate.update(
          """
          INSERT INTO viettelpost_mock_shipment
          (order_number, order_reference, status, status_name, receiver_name, receiver_phone,
           receiver_address, cod_amount, weight, updated_at)
          VALUES (?, ?, 100, ?, ?, ?, ?, ?, ?, NOW())
          """,
          number,
          request.orderReference(),
          "Đã tạo vận đơn (MOCK)",
          request.receiverName(),
          request.receiverPhone(),
          request.receiverAddress(),
          request.codAmount(),
          request.weight());
    } catch (DuplicateKeyException duplicate) {
      return findByReference(request.orderReference());
    }
    return get(number);
  }

  @Transactional
  public MockShipmentResponse updateStatus(String orderNumber, Integer status) {
    MockShipmentResponse current = get(orderNumber);
    if (status == null
        || !((current.status() == 100 && status == 200)
            || (current.status() == 200 && status == 500)
            || (current.status() == 500 && status == 501))) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Chỉ cho phép chuyển trạng thái 100->200, 200->500 hoặc 500->501; hiện tại="
              + current.status());
    }
    String statusName =
        switch (status) {
          case 200 -> "ViettelPost đã quét nhập doanh thu";
          case 500 -> "Đang giao hàng - Đơn hàng đang trên đường giao tới bạn";
          case 501 -> "Giao hàng thành công";
          default ->
              throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trạng thái không hợp lệ");
        };
    int changed =
        jdbcTemplate.update(
            """
            UPDATE viettelpost_mock_shipment SET status = ?, status_name = ?, updated_at = NOW()
             WHERE order_number = ? AND status = ?
            """,
            status,
            statusName,
            orderNumber,
            current.status());
    if (changed == 0) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Vận đơn đã được cập nhật bởi một yêu cầu khác");
    }

    viettelPostMockClient.sendStatus(get(orderNumber));
    return get(orderNumber);
  }

  @Transactional(readOnly = true)
  public MockShipmentResponse get(String orderNumber) {
    List<MockShipmentResponse> rows =
        jdbcTemplate.query(
            """
            SELECT * FROM viettelpost_mock_shipment WHERE order_number = ?
            """,
            this::mapShipment,
            orderNumber);
    if (rows.isEmpty())
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy vận đơn MOCK");
    return rows.get(0);
  }

  private MockShipmentResponse findByReference(String reference) {
    List<MockShipmentResponse> rows =
        jdbcTemplate.query(
            """
            SELECT * FROM viettelpost_mock_shipment WHERE order_reference = ?
            """,
            this::mapShipment,
            reference);
    if (rows.isEmpty())
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Không thể tạo vận đơn MOCK");
    return rows.get(0);
  }

  private MockShipmentResponse mapShipment(java.sql.ResultSet rs, int rowNum)
      throws java.sql.SQLException {
    Timestamp updated = rs.getTimestamp("updated_at");
    return new MockShipmentResponse(
        rs.getString("order_number"),
        rs.getString("order_reference"),
        rs.getInt("status"),
        rs.getString("status_name"),
        rs.getString("receiver_name"),
        rs.getString("receiver_phone"),
        rs.getString("receiver_address"),
        rs.getLong("cod_amount"),
        (Integer) rs.getObject("weight"),
        updated == null ? LocalDateTime.now() : updated.toLocalDateTime());
  }

  public void insertStatus(String orderNumber, int i) {}
}
