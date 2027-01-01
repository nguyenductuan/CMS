package com.vt.cms.buyerProfile.api;

import com.vt.cms.base.response.ApiResponse;
import com.vt.cms.buyerProfile.application.dto.AddShippingAddressRequest;
import com.vt.cms.buyerProfile.application.dto.ShippingAddressResponse;
import com.vt.cms.buyerProfile.application.service.BuyerProfileService;
import com.vt.cms.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/v1/buyer")
@RequiredArgsConstructor
public class BuyerProfileController {

  private final BuyerProfileService buyerProfileService;

  @PostMapping("/shipping-address")
  public ResponseEntity<ApiResponse> addShippingAddress(
      @Valid @RequestBody AddShippingAddressRequest request, HttpServletRequest httpRequest) {
    Integer userId = (Integer) httpRequest.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    ShippingAddressResponse address = buyerProfileService.addShippingAddress(userId, request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(new ApiResponse(201, "Thêm địa chỉ nhận hàng thành công", address));
  }

  @GetMapping("/shipping-addresses")
  public ResponseEntity<ApiResponse> getShippingAddresses(HttpServletRequest httpRequest) {
    Integer userId = (Integer) httpRequest.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    List<ShippingAddressResponse> addresses = buyerProfileService.getShippingAddresses(userId);
    return ResponseEntity.ok(
        new ApiResponse(200, "Lấy danh sách địa chỉ nhận hàng thành công", addresses));
  }
}
