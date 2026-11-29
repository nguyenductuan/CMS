package com.vt.cms.order.application.dto.response;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class OrderItemResponse {
  //    private Integer productId;
  //    private Integer quantity;
  //    private String productName;
  //    private BigDecimal priceCampain;
  //    private BigDecimal priceDiscount;
  //    private  Integer stockCampain;
  //    private  Integer campaignId;
  private Integer skuId;
  private String skuCode;
  private String skuName;
  private String skuImage;
  private BigDecimal unitPrice;
  private Integer quantity;
  private BigDecimal totalPrice;
}
