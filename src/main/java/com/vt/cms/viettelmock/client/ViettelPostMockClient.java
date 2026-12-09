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

  private String token =
      "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIyIiwidXNlcklkIjoyLCJ1c2VybmFtZSI6ImFiYzEyMzQ1NiIsInJvbGUiOiJCVVlFUiIsImlhdCI6MTc5NjgzMzI3MywiZXhwIjoxNzk2ODM2ODczfQ.O6-PMpZSP_wBJvB0xg_vSa6NzxNGnWG5Jz0yUsH8rOs";

  public MockShipmentResponse createShipment(MockCreateShipmentRequest request) {
    return RestClient.create(properties.getBaseUrl())
        .post()
        .uri("/internal/mock/viettelpost/orders")
        .body(request)
        .retrieve()
        .body(MockShipmentResponse.class);
  }

  public void sendStatus(MockShipmentResponse shipment) {
    //    RestClient client = restClientBuilder.build();
    //
    //    client
    //        .post()
    //        .uri(webhookUrl)
    //        .contentType(MediaType.APPLICATION_JSON)
    //        .body(shipment)
    //        .retrieve()
    //        .toBodilessEntity();
    System.out.println("========== SEND STATUS START ==========");
    System.out.println("Webhook URL: " + webhookUrl);
    System.out.println("Shipment: " + shipment);

    try {
      RestClient client = restClientBuilder.build();

      client
          .post()
          .uri(webhookUrl)
          .header("Authorization", "Bearer " + token)
          .contentType(MediaType.APPLICATION_JSON)
          .body(shipment)
          .retrieve()
          .toBodilessEntity();

      System.out.println("========== SEND STATUS SUCCESS ==========");

    } catch (Exception ex) {
      System.out.println("========== SEND STATUS ERROR ==========");
      System.out.println("Webhook HTTP status: {}" + ex.getStackTrace());
      throw ex;
    }
  }
}
