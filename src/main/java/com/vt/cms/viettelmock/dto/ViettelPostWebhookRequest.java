package com.vt.cms.viettelmock.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Callback payload intentionally mirrors MockShipmentResponse so the mock provider
 * and the CMS webhook share one contract.
 */
public record ViettelPostWebhookRequest(
    @NotBlank String orderNumber,
    @NotBlank String orderReference,
    @NotNull Integer status,
    String statusName,
    String receiverName,
    String receiverPhone,
    String receiverAddress,
    Long codAmount,
    Integer weight,
    LocalDateTime updatedAt
) {}
