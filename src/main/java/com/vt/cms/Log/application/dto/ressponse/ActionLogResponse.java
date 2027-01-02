package com.vt.cms.Log.application.dto.ressponse;

import com.vt.cms.Log.domain.enums.RoleAction;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ActionLogResponse {
  private Integer id;
  private Integer orderId;
  private String action;
  private RoleAction roleAction;
  private String description;
  private LocalDateTime createTime;
}
