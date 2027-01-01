package com.vt.cms.buyerProfile.domain.entity;

import lombok.Data;

@Data
public class ShippingAddress {
  private Integer id;
  private String receiverName;
  private String receiverPhone;
  private String address;
  private String province;
  private String district;
  private String ward;
  private Integer userId;
  private Integer isDefault;
  private String addressDetail;
}
