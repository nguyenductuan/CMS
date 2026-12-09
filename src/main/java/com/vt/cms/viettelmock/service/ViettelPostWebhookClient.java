package com.vt.cms.viettelmock.service;

import com.vt.cms.viettelmock.dto.MockShipmentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Sends ViettelPost mock status callbacks to the CMS webhook endpoint over HTTP.
 */
@Component
@RequiredArgsConstructor
public class ViettelPostWebhookClient {

  private final RestClient.Builder restClientBuilder;

  @Value("${viettel.mock.webhook-url}")
  private String webhookUrl;

  @Value("${viettel.mock.webhook-token:}")
  private String webhookToken;

  public void sendStatus(MockShipmentResponse shipment) {
    RestClient client = restClientBuilder.build();

    client.post()
        .uri(webhookUrl)
        .contentType(MediaType.APPLICATION_JSON)
        .headers(headers -> {
          if (webhookToken != null && !webhookToken.isBlank()) {
            headers.set("X-Webhook-Token", webhookToken);
          }
        })
        .body(shipment)
        .retrieve()
        .toBodilessEntity();
  }
}
