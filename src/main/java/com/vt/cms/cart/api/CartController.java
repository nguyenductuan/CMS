package com.vt.cms.cart.api;

import com.vt.cms.base.response.APIRessponse;
import com.vt.cms.cart.application.dto.req.AddCartRequest;
import com.vt.cms.cart.application.dto.req.DeleteRequest;
import com.vt.cms.cart.application.service.CartService;
import com.vt.cms.security.JwtAuthenticationFilter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("v1/cart")
@SecurityRequirement(name = "bearerAuth")
public class CartController {

  private final CartService cartService;

  public CartController(CartService cartService) {
    this.cartService = cartService;
  }

  @PostMapping("addcart")
  public ResponseEntity<APIRessponse> addToCart(
      @RequestBody AddCartRequest request, HttpServletRequest httpRequest) {
    Integer userId = (Integer) httpRequest.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    cartService.addToCart(request, userId);
    return ResponseEntity.ok(new APIRessponse(200, "Thêm sản phẩm vào giỏ hàng thành công"));
  }

  @GetMapping("list")
  public ResponseEntity<APIRessponse> listCart(HttpServletRequest httpRequest) {
    Integer userId = (Integer) httpRequest.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    return ResponseEntity.ok(new APIRessponse(200, "Success", cartService.getCart(userId)));
  }

  @GetMapping("count")
  public ResponseEntity<APIRessponse> countProductCart(HttpServletRequest httpRequest) {
    Integer userId = (Integer) httpRequest.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    return ResponseEntity.ok(
        new APIRessponse(200, "Success", cartService.getCartItemCount(userId)));
  }

  @DeleteMapping("/delete")
  /**
   * Xóa dữ liệu delete product and cart. Các tham số đầu vào và kết quả được xác định theo chữ ký
   * phương thức.
   */
  public ResponseEntity<APIRessponse> deleteProductAndCart(
      @Valid @RequestBody DeleteRequest request) {
    int deletedCount = cartService.deleteproductAndCart(request);
    return ResponseEntity.ok(
        new APIRessponse(200, "Xóa sản phẩm khỏi giỏ hàng thành công", deletedCount));
  }
}
