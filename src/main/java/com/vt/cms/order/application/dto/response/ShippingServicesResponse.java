package com.vt.cms.order.application.dto.response;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ShippingServicesResponse {
  private Integer id;
  private String serviceCode;
  private String serviceName;
  private BigDecimal fee;
}
