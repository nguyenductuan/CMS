package com.vt.cms.product.application.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vt.cms.product.application.dto.product.AttributeRequest;
import com.vt.cms.product.application.dto.product.SkuRequest;
import com.vt.cms.product.application.dto.product.TypeProductRequest;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class ProductResponse {
  private Integer id;
  private String name;
  private String description;
  @JsonIgnore private String jsonAttributesRaw;
  @JsonIgnore private String typeProductsRaw;
  private List<AttributeRequest> jsonAttributes;
  private List<TypeProductRequest> typeProducts;
  private String jsonAttributesName;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private String jsonImages;
  private String jsonMedias;
  private Integer stock;
  private Integer totalSolid;
  private String createdBy;
  private String cancelReason;
  private String isDeleted;
  private String typeProductsName;
  private List<SkuRequest> skus;
  private Integer skuCount;
  private String cancelBy;
  private String cancelByRole;
  private LocalDateTime cancelAt;
  private String status;
  private String approveBy;
  private String approveByRole;
  private LocalDateTime approvedTime;
}
