package com.vt.cms.payment.application.service;

import com.vt.cms.payment.application.dto.request.ViettelPostWebhookRequest;
import jakarta.validation.Valid;

public interface WebhookService {

  void handel(@Valid ViettelPostWebhookRequest request);
}
