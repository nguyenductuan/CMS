package com.vt.cms.order.api;

import com.vt.cms.order.application.dto.request.OrderCancelRequest;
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

  //    @PutMapping("/prepared")
  //
  //    public ResponseEntity<APIRessponse> preparedOrder(@PathVariable Integer orderId,@Valid
  // @RequestBody PreparedOrderRequest1 request){
  //        log.info("API prepared order. orderId={}", orderId);
  //        orderService.preparedOrder(request, true);
  //        return ResponseEntity.ok(new APIRessponse(200, "Đã chọn kho, đơn hàng đang chuẩn bị"));
  //    }
  @PostMapping("order_cancel")
  public void cancelOrder(@RequestBody OrderCancelRequest request, HttpServletRequest httpRequest) {
    log.info("API cancel order");
    Integer userID = (Integer) httpRequest.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    String role = (String) httpRequest.getAttribute(JwtAuthenticationFilter.ROLE_ATTRIBUTE);
    buyerOrderService.cancelorder(request, userID, CancelSource.valueOf(role));
  }
}
