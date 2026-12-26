package com.vt.cms.product.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum SkuStatus {
  ACTIVE,
  INACTIVE;

  @JsonCreator
  public static SkuStatus fromValue(String value) {
    if (value == null) {
      return null;
    }

    try {
      return SkuStatus.valueOf(value);
    } catch (IllegalArgumentException e) {
      return null;
    }
  }
}
