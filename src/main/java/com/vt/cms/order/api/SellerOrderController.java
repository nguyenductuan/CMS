package com.vt.cms.order.api;

import com.vt.cms.order.application.dto.request.OrderCancelRequest;
import com.vt.cms.order.application.dto.request.OrderPrepareRequest;
import com.vt.cms.order.application.service.BuyerOrderService;
import com.vt.cms.order.domain.enums.CancelSource;
import com.vt.cms.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/s/v1/order")
@RequiredArgsConstructor
@Slf4j
public class SellerOrderController {

  private final BuyerOrderService buyerOrderService;

  @PostMapping("order_cancel")
  public void cancelOrder(@RequestBody OrderCancelRequest request, HttpServletRequest httpRequest) {
    log.info("API cancel order");
    Integer userID = (Integer) httpRequest.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    String role = (String) httpRequest.getAttribute(JwtAuthenticationFilter.ROLE_ATTRIBUTE);
    buyerOrderService.cancelorder(request, userID, CancelSource.valueOf(role));
  }

  @PostMapping("/prepare_order")
  public void prepareOrder(
      @RequestBody OrderPrepareRequest request, HttpServletRequest httpRequest) {

    Integer userID = (Integer) httpRequest.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    String role = (String) httpRequest.getAttribute(JwtAuthenticationFilter.ROLE_ATTRIBUTE);
    buyerOrderService.prepareOrder(request, userID);
  }
}
