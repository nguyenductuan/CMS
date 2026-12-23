package com.vt.cms.product.application.dto.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductRejectRequest {
  private Integer productId;
  @NotNull private String reason;
}
