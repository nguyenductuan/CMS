package com.vt.cms.product.application.dto.response;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ProductBuyerResponse {
  private Integer productId;
  private Integer campaignId;
  private String name;
  private BigDecimal price;
  private BigDecimal priceDiscount;
  private String imageUrl;
}
