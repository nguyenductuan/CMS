package com.vt.cms.order.application.dto.request;

import lombok.Data;

@Data
public class OrderShippingRequest {
  private String address_detail;
  private String receiver_name;
  private String receiver_phone;
}
