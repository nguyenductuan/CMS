package com.vt.cms.tracking.application.service;

import com.vt.cms.order.domain.enums.EvtpOrderStatus;
import com.vt.cms.order.domain.enums.OrderTrackingStatus;
import com.vt.cms.tracking.application.dto.response.TrackingRessponse;
import java.util.List;

public interface TrackingService {
  void createtracking(List<Integer> orderIds, OrderTrackingStatus orderTrackingStatus);

  List<TrackingRessponse> listtracking(Integer orderId);

  void createtracking(
      Integer orderIds, EvtpOrderStatus evtpOrderStatus, Integer status, String OrderNumber);
}
