package com.vt.cms.order.application.dto.request;

import java.util.List;
import lombok.Data;

@Data
public class OrderPrepareRequest {
  private List<Integer> orderIds;
  private String warehouseCode;
  private String warehouseName;
}
