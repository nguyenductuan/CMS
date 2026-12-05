package com.vt.cms.viettelmock.dto;

import java.math.BigDecimal;

public record MockCreateShipmentRequest(
    String orderReference,
    String receiverName,
    String receiverPhone,
    String receiverAddress,
    BigDecimal codAmount,
    String weight) {}
