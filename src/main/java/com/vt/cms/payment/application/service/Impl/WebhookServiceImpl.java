package com.vt.cms.payment.application.service.Impl;

import com.vt.cms.Log.application.service.ActionLogService;
import com.vt.cms.order.application.service.BuyerOrderService;
import com.vt.cms.order.domain.enums.EvtpOrderStatus;
import com.vt.cms.order.domain.enums.OrderTrackingStatus;
import com.vt.cms.payment.application.dto.request.ViettelPostWebhookRequest;
import com.vt.cms.payment.application.service.WebhookService;
import com.vt.cms.tracking.application.service.TrackingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WebhookServiceImpl implements WebhookService {
  private final BuyerOrderService buyerOrderService;
  private final TrackingService trackingService;
  private final ActionLogService actionLogService;

  @Override
  public void handel(ViettelPostWebhookRequest request) {
    Integer orderId = request.getOrderReference();

    // Convert tranjg thais ddown cuar Viettel sang F2C
    EvtpOrderStatus evtpstatus = EvtpOrderStatus.fromCode(request.getStatus().toString());

    OrderTrackingStatus orderstatus = OrderTrackingStatus.fromEvtpStatus(evtpstatus.getCode());

    System.out.println("orderstatus" + orderstatus.getOrderStatus());
    System.out.println("orderId " + orderId);

    // Update đơn hàng
    buyerOrderService.uploadOrderStatus(List.of(orderId), orderstatus.getOrderStatus(), null);
    // Thêm mới vào tracking
    trackingService.createtracking(
        orderId, evtpstatus, request.getStatus(), request.getOrderNumber());
    // Thêm action log
    actionLogService.writelog(orderId, evtpstatus, orderstatus, request.getOrderNumber());
  }
}
