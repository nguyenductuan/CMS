package com.vt.cms.cart.application.dto.req;

import lombok.Data;

@Data
public class AddCartRequest {
  private Integer campaign_id;
  private Integer product_id;
  private Integer quantity;
  private Integer sku_id;
}
