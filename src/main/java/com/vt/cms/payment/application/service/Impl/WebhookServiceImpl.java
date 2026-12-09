package com.vt.cms.payment.application.service.Impl;

import com.vt.cms.payment.application.dto.request.ViettelPostWebhookRequest;
import com.vt.cms.payment.application.service.WebhookService;
import org.springframework.stereotype.Service;

@Service
public class WebhookServiceImpl implements WebhookService {
  @Override
  public void handel(ViettelPostWebhookRequest request) {
    Integer status = request.getStatus();
    final int orderId;
    try {
      orderId = Integer.parseInt(request.getOrderReference());
    } catch (NumberFormatException ex) {
      System.out.println(ex.getMessage());
    }
    System.out.println("order" + status);
  }
}
