package com.vt.cms.payment.application.dto.request;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ViettelPostWebhookRequest {
  private String orderNumber;
  private Integer orderReference;
  private Integer status;
  private String statusName;
  private String receiverName;
  private String receiverPhone;
  private String receiverAddress;
  private Long codAmount;
  private Integer weight;
  private LocalDateTime updatedAt;
}
