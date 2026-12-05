package com.vt.cms.warehouse.application.dto.request;

import lombok.Data;

@Data
public class WarehouseRequest {
  private String warehouse_code;
  private String warehouse_name;
  private String phone_number;
  private Integer province_code;
  private String province_name;
  private Integer province_id;
  private String street;
  private String address_detail;
  private Integer ward_code;
  private String ward_name;
  private Integer ward_id;
  private Boolean address_is_default = false;
}
