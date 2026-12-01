package com.vt.cms.order.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum TypePersonCancel {
  /** SYSTEM: Hủy bởi sàn */
  SYSTEM("SYSTEM"),

  /** ADMIN_CMS: Hủy bởi admin cms */
  ADMIN_CMS("ADMIN_CMS"),

  /** SELLER: Hủy bởi seller */
  SELLER("SELLER"),

  /** BUYER: Hủy bởi buyer */
  BUYER("BUYER"),

  /** SHIPPING_UNIT: Hủy bởi Viettel Post */
  SHIPPING_UNIT("SHIPPING_UNIT");

  private final String value;
}
