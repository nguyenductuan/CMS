package com.vt.cms.order.application.dto.request;

import lombok.Data;

@Data
public class OrderCancelRequest {
  private Integer orderId;
  private String notecancel;
}
