package com.vt.cms.Log.application.service;

import com.vt.cms.order.domain.enums.EvtpOrderStatus;
import com.vt.cms.order.domain.enums.OrderTrackingStatus;

public interface ActionLogService {
  void writelog(
      Integer orderIds,
      EvtpOrderStatus evtpOrderStatus,
      OrderTrackingStatus orderstatus,
      String OrderNumber);
}
