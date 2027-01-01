package com.vt.cms.buyerProfile.application.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ShippingAddressResponse {
  private Integer id;
  private String receiverName;
  private String receiverPhone;
  private String address;
  private String province;
  private String district;
  private String ward;
  private Integer userId;
  private String addressDetail;
  private Integer isDefault;
}
