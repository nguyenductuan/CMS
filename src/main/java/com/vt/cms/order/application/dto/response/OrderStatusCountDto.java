package com.vt.cms.order.application.dto.response;

import com.vt.cms.order.domain.enums.OrderStatus;
import lombok.Data;

@Data
public class OrderStatusCountDto {
  private OrderStatus statusCode;
  private Integer total;
}
