package com.vt.cms.viettelmock.client;

import com.vt.cms.viettelmock.config.ViettelMockProperties;
import com.vt.cms.viettelmock.dto.MockCreateShipmentRequest;
import com.vt.cms.viettelmock.dto.MockShipmentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class ViettelPostMockClient {
  private final ViettelMockProperties properties;
  private final RestClient.Builder restClientBuilder;

  @Value("${viettel.mock.webhook-url}")
  private String webhookUrl;

  public MockShipmentResponse createShipment(MockCreateShipmentRequest request) {
    return RestClient.create(properties.getBaseUrl())
        .post()
        .uri(webhookUrl)
        .body(request)
        .retrieve()
        .body(MockShipmentResponse.class);
  }

  public void sendStatus(MockShipmentResponse shipment) {
    RestClient client = restClientBuilder.build();

    client
        .post()
        .uri(webhookUrl)
        .contentType(MediaType.APPLICATION_JSON)
        .body(shipment)
        .retrieve()
        .toBodilessEntity();
  }
}
