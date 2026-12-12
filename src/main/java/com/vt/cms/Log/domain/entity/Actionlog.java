package com.vt.cms.Log.domain.entity;

import com.vt.cms.Log.domain.enums.RoleAction;
import lombok.Data;

@Data
public class Actionlog {
  private Integer orderId;
  private String action;
  private RoleAction roleAction;
  private String description;
  private String orderNumber;
}
