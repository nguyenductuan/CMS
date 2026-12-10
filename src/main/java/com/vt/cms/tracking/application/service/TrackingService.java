package com.vt.cms.tracking.application.service;

import com.vt.cms.order.domain.enums.EvtpOrderStatus;
import com.vt.cms.order.domain.enums.OrderTrackingStatus;
import java.util.List;

public interface TrackingService {
  void createtracking(List<Integer> orderIds, OrderTrackingStatus orderTrackingStatus);

  void createtracking(
      Integer orderIds, EvtpOrderStatus evtpOrderStatus, Integer status, String OrderNumber);
}
