package com.vt.cms.warehouse.application.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class WarehouseInventoryResponse {
  private Integer warehouseId;
  private String warehouseName;
  private Integer skuId;
  private String skuCode;
  private Integer productId;
  private String productName;
  private Integer quantity;
  private LocalDateTime updatedAt;
}
