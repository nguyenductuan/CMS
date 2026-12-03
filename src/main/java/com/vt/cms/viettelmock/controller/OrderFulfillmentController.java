package com.vt.cms.viettelmock.controller;

import com.vt.cms.viettelmock.dto.MockShipmentResponse;
import com.vt.cms.viettelmock.service.OrderFulfillmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "viettel.mock", name = "enabled", havingValue = "true")
public class OrderFulfillmentController {
    private final OrderFulfillmentService fulfillmentService;

    @PostMapping("/s/v1/orders/prepare")
    @ResponseStatus(HttpStatus.OK)
    public List<OrderFulfillmentService.PrepareOrderResult> prepare(
            @Valid @RequestBody OrderFulfillmentService.PrepareOrdersRequest request) {
        return fulfillmentService.prepare(request);
    }

    @PutMapping("/s/v1/orders/{orderId}/shipping-address")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void saveShippingAddress(
            @PathVariable Integer orderId,
            @Valid @RequestBody OrderFulfillmentService.ShippingAddressRequest request) {
        fulfillmentService.saveShippingAddress(orderId, request);
    }
    @PutMapping("/internal/mock/viettelpost/orders/{orderNumber}/status")
    public MockShipmentResponse updateStatus(
            @PathVariable String orderNumber, @Valid @RequestBody UpdateShipmentStatusRequest request) {
        return fulfillmentService.updateShipmentStatus(orderNumber, request.status());
    }

    public record UpdateShipmentStatusRequest(@NotNull Integer status) {}
}