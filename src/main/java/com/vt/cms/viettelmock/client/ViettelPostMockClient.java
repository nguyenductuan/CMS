package com.vt.cms.viettelmock.client;

import com.vt.cms.viettelmock.config.ViettelMockProperties;
import com.vt.cms.viettelmock.dto.MockCreateShipmentRequest;
import com.vt.cms.viettelmock.dto.MockShipmentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class ViettelPostMockClient {
  private final ViettelMockProperties properties;
  private final RestClient.Builder restClientBuilder;

  public MockShipmentResponse createShipment(MockCreateShipmentRequest request) {
    return RestClient.create(properties.getBaseUrl())
        .post()
        .uri("/internal/mock/viettelpost/orders")
        .body(request)
        .retrieve()
        .body(MockShipmentResponse.class);
  }

  public void sendStatus(MockShipmentResponse shipment) {
    String webhookToken = properties.getWebhookToken();
    if (webhookToken == null || webhookToken.isBlank()) {
      throw new IllegalStateException(
          "Missing Viettel mock webhook token: configure viettel.mock.webhook-token");
    }

    restClientBuilder
        .build()
        .post()
        .uri(properties.getWebhookUrl())
        .header("X-Viettel-Webhook-Token", webhookToken)
        .contentType(MediaType.APPLICATION_JSON)
        .body(shipment)
        .retrieve()
        .toBodilessEntity();
  }
}
