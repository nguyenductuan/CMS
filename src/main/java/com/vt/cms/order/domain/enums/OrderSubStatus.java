package com.vt.cms.order.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderSubStatus {
  WAIT_SHIPPING("Chờ chuẩn bị lấy hàng"),
  PREPARING("Đã chuẩn bị hàng");
  private final String value;
}
