package com.vt.cms.product.api;

import com.vt.cms.base.request.PageRequest;
import com.vt.cms.base.response.ApiResponse;
import com.vt.cms.base.response.BaseResponse;
import com.vt.cms.base.response.PagingResponse;
import com.vt.cms.product.application.dto.req.CreateProductRequest;
import com.vt.cms.product.application.dto.req.ProductRejectRequest;
import com.vt.cms.product.application.dto.response.ProductResponse;
import com.vt.cms.product.application.service.ProductService;
import com.vt.cms.security.JwtAuthenticationFilter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("v1/product")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {
  private final ProductService productService;

  public ProductController(ProductService productService) {
    this.productService = productService;
  }

  // Danh sách sp
  @GetMapping("listproduct")
  public BaseResponse<PagingResponse<List<ProductResponse>>> listProduct(
      @ModelAttribute PageRequest request) {
    return productService.listproduct(request);
  }

  // Duyệt sản phẩm
  @PutMapping("approve/{productId}")
  public ResponseEntity<ApiResponse> approvedProduct(
      @PathVariable Integer productId, HttpServletRequest httpRequest) {
    log.info("Request approve product. productId={}", productId);
    Integer userId = (Integer) httpRequest.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    productService.approvedProduct(productId, userId);
    return ResponseEntity.ok(new ApiResponse(200, "Duyệt sản phẩm thành công"));
  }

  // Từ chối sản phẩm đang chờ duyệt
  @PostMapping("reject")
  public ResponseEntity<ApiResponse> rejectProduct(
      @RequestBody ProductRejectRequest requestReject, HttpServletRequest request) {
    Integer userId = (Integer) request.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    String role = (String) request.getAttribute(JwtAuthenticationFilter.ROLE_ATTRIBUTE);
    productService.rejectProduct(
        requestReject.getProductId(), userId, requestReject.getReason(), role);
    return ResponseEntity.ok(new ApiResponse(200, "Từ chối sản phẩm thành công"));
  }

  // Chi tiết sp
  @GetMapping("detail/{productId}")
  public ResponseEntity<ApiResponse> productDetail(@PathVariable Integer productId) {
    ProductResponse response = productService.detail(productId);
    return ResponseEntity.ok(new ApiResponse(200, "Thành công", response));
  }

  // Thêm mới sản phẩm
  @PostMapping("addProduct")
  public ResponseEntity<ApiResponse> addProduct(
      @Valid @RequestBody CreateProductRequest request, HttpServletRequest httpRequest) {
    Integer userId = (Integer) httpRequest.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    String role = (String) httpRequest.getAttribute(JwtAuthenticationFilter.ROLE_ATTRIBUTE);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            new ApiResponse(
                201, "Thêm mới thành công", productService.addProduct(request, userId, role)));
  }

  // Xóa sản phẩm
  @DeleteMapping("deleteProduct/{productId}")
  public ResponseEntity<ApiResponse> deleteProduct(
      @PathVariable Integer productId, HttpServletRequest request) {
    log.info("Request delete product. productId={}", productId);
    Integer userId = (Integer) request.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    String role = (String) request.getAttribute(JwtAuthenticationFilter.ROLE_ATTRIBUTE);
    productService.deleteProduct(productId, role, userId);
    return ResponseEntity.ok(new ApiResponse(200, "Xóa sản phẩm thành công"));
  }

  // Sửa sản phẩm
  @PutMapping("editProduct/{id}")
  public ResponseEntity<ApiResponse> editProduct(
      @PathVariable Integer id,
      @Valid @RequestBody CreateProductRequest createProductRequest,
      HttpServletRequest httpServletRequest) {
    log.info("Request update product. productId={}", id);
    Integer userId =
        (Integer) httpServletRequest.getAttribute(JwtAuthenticationFilter.USER_ID_ATTRIBUTE);
    String role = (String) httpServletRequest.getAttribute(JwtAuthenticationFilter.ROLE_ATTRIBUTE);
    productService.editProduct(id, createProductRequest, userId, role);
    return ResponseEntity.ok(new ApiResponse(200, "Cập nhật sản phẩm thành công"));
  }
}
