package com.vt.cms.tracking.application.dto.response;

import lombok.Data;

@Data
public class TrackingRessponse {
  private Integer orderId;
  private String createdBy;
  private String evtpOrderStatus;
  private String orderEvtpId;
  private String orderTrackingStatus;
  private String updatedBy;
  private String buyerMsg;
  private String images;
}
