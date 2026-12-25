package com.vt.cms.product.application.dto.product;

import com.vt.cms.product.domain.enums.SkuStatus;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class SkuRequest {
  private Integer skuId;
  private String attribute;
  private String typeProduct;
  private String imageUrl;
  @NotNull private String skuCode;
  @NotNull private BigDecimal price;
  @NotNull private Integer stock;
  private String weightGram;
  private String lengthCm;
  private String widthCm;
  private String heightCm;
  @NotNull private SkuStatus status;
  private String attrIndex;
  private Integer typeProductIndex;
}
