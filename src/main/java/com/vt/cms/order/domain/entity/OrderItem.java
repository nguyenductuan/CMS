package com.vt.cms.order.domain.entity;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class OrderItem {
  private Integer id;
  private Integer quantity;
  private BigDecimal unitPrice;
  private BigDecimal originalPrice;
  private String productName;
  //  private Integer product_id;
  private BigDecimal totalPrice;
  private Integer orderId;
  private Integer skuId;
  private String skuImage;
  private Integer campaignId;
  private Integer totalWeight;
}
