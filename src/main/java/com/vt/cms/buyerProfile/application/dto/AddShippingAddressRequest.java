package com.vt.cms.buyerProfile.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddShippingAddressRequest(
    @NotBlank @Size(max = 150) String receiverName,
    @NotBlank @Size(max = 30) String receiverPhone,
    @NotBlank @Size(max = 500) String address) {}
