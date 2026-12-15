package com.vt.cms.viettelmock.client;

import com.vt.cms.account.application.dto.LoginRequest;
import com.vt.cms.account.application.resp.LoginResponse;
import com.vt.cms.base.response.BaseResponse;
import com.vt.cms.viettelmock.config.ViettelMockProperties;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class ViettelPostTokenManager {
  private static final long EXPIRATION_SKEW_SECONDS = 30L;

  private final ViettelMockProperties properties;
  private final RestClient.Builder restClientBuilder;

  private volatile String accessToken;
  private volatile Instant expiresAt = Instant.EPOCH;

  public String getAccessToken() {
    if (isTokenValid()) {
      return accessToken;
    }

    synchronized (this) {
      if (isTokenValid()) {
        return accessToken;
      }
      login();
      return accessToken;
    }
  }

  private boolean isTokenValid() {
    return StringUtils.hasText(accessToken)
        && Instant.now().isBefore(expiresAt);
  }

  private void login() {
    if (!StringUtils.hasText(properties.getUsername())
        || !StringUtils.hasText(properties.getPassword())) {
      throw new IllegalStateException(
          "Missing Viettel mock credentials: configure viettel.mock.username and viettel.mock.password");
    }

    LoginRequest request = new LoginRequest();
    request.setUsername(properties.getUsername());
    request.setPassword(properties.getPassword());

    BaseResponse<LoginResponse> response =
        restClientBuilder
            .build()
            .post()
            .uri(properties.getBaseUrl() + "/v1/auth/login")
            .body(request)
            .retrieve()
            .body(new org.springframework.core.ParameterizedTypeReference<
                BaseResponse<LoginResponse>>() {});

    if (response == null
        || response.getData() == null
        || !StringUtils.hasText(response.getData().getAccessToken())) {
      throw new IllegalStateException("Viettel mock login did not return an access token");
    }

    LoginResponse login = response.getData();
    this.accessToken = login.getAccessToken();

    long expiresIn = login.getExpiresIn();
    long cacheSeconds = Math.max(0L, expiresIn - EXPIRATION_SKEW_SECONDS);
    this.expiresAt = Instant.now().plusSeconds(cacheSeconds);
  }
}
