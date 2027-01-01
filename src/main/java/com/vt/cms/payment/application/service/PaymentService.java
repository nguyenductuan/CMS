package com.vt.cms.payment.application.service;

import com.vt.cms.payment.application.dto.request.PaymentRequest;
import com.vt.cms.payment.application.dto.request.PaymentupdateRequest;
import com.vt.cms.payment.application.dto.response.PaymentResponse;

public interface PaymentService {
  PaymentResponse creatpayment(PaymentRequest request);

  void updatePaymentFromPartnerTest(PaymentupdateRequest request);
}
