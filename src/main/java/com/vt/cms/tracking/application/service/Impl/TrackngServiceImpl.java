package com.vt.cms.tracking.application.service.Impl;

import com.vt.cms.order.domain.entity.OrderTracking;
import com.vt.cms.order.domain.enums.EvtpOrderStatus;
import com.vt.cms.order.domain.enums.OrderTrackingStatus;
import com.vt.cms.order.domain.repository.OrderTrackingRepository;
import com.vt.cms.tracking.application.dto.response.TrackingRessponse;
import com.vt.cms.tracking.application.service.TrackingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class TrackngServiceImpl implements TrackingService {
  private final OrderTrackingRepository orderTrackingRepository;

  @Override
  public void createtracking(List<Integer> orderIds, OrderTrackingStatus orderTrackingStatus) {
    List<OrderTracking> ordertracking =
        orderIds.stream().map(id -> buildtrackingstatus(id, orderTrackingStatus)).toList();
    orderTrackingRepository.createtracking(ordertracking);
  }

  @Override
  public List<TrackingRessponse> listtracking(Integer orderId) {
    return orderTrackingRepository.listtracking(orderId);
  }

  public void createtracking(
      Integer orderIds, EvtpOrderStatus evtpOrderStatus, Integer status, String OrderNumber) {
    String buyer_msg = buyermessageTracking(evtpOrderStatus);
    orderTrackingRepository.createtracking1(
        orderIds, evtpOrderStatus, status, OrderNumber, buyer_msg);
  }

  public String buyermessageTracking(EvtpOrderStatus evtpstatus) {
    String buyer_msg = evtpstatus.getDescription();
    return buyer_msg;
  }

  public OrderTracking buildtrackingstatus(Integer id, OrderTrackingStatus orderTrackingStatus) {
    OrderTracking orderTracking = new OrderTracking();
    orderTracking.setBuyerMsg(orderTrackingStatus.getBuyerMsg());
    orderTracking.setOrderId(id);
    orderTracking.setOrderTrackingStatus(orderTrackingStatus);

    return orderTracking;
  }
}
