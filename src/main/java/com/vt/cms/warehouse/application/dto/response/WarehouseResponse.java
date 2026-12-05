package com.vt.cms.warehouse.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class WarehouseResponse {

  @Schema(description = "ID kho")
  @JsonProperty("id")
  private Integer id;

  @Schema(description = "Mã kho")
  @JsonProperty("warehouse_code")
  private String warehouse_code;

  @Schema(description = "Tên kho")
  @JsonProperty("warehouse_name")
  private String warehouse_name;

  @Schema(description = "Số điện thoại")
  @JsonProperty("phone_number")
  private String phone_number;

  @Schema(description = "Mã tỉnh/thành phố")
  @JsonProperty("province_code")
  private Integer province_code;

  @Schema(description = "Tên tỉnh/thành phố")
  @JsonProperty("province_name")
  private String province_name;

  @Schema(description = "ID tỉnh/thành phố")
  @JsonProperty("province_id")
  private Integer province_id;

  @Schema(description = "Đường")
  @JsonProperty("street")
  private String street;

  @Schema(description = "Địa chỉ chi tiết")
  @JsonProperty("address_detail")
  private String address_detail;

  @Schema(description = "Mã phường/xã")
  @JsonProperty("ward_code")
  private Integer ward_code;

  @Schema(description = "Tên phường/xã")
  @JsonProperty("ward_name")
  private String ward_name;

  @Schema(description = "ID phường/xã")
  @JsonProperty("ward_id")
  private Integer ward_id;

  @Schema(description = "Kho mặc định")
  @JsonProperty("address_is_default")
  private Boolean address_is_default;
}
