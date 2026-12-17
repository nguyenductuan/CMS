package com.vt.cms.cart.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class CartItem {
  private String id;
  private Integer cartId;
  private int productId;
  private Integer skuId;
  private Integer quantity;
  private String productName;
  private BigDecimal priceCampaign;
  private BigDecimal priceCampaignDiscount;
  private Integer campaignId;
  private LocalDateTime campaignEndTime;
}
