package com.vt.cms.order.application.dto.response;

import com.vt.cms.order.domain.entity.OrderItem;
import com.vt.cms.order.domain.enums.OrderStatus;
import com.vt.cms.order.domain.enums.OrderSubStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class OrderDetailResponse {
  private Integer orderId;
  private LocalDateTime createdAt;
  private LocalDateTime deliveredAt;
  private LocalDateTime cancelAt;
  private BigDecimal totalAmout;
  private OrderStatus orderStatus;
  private OrderSubStatus orderSubStatus;
  private String trackingNumber;
  private List<OrderItem> orderitems;
}
