package com.vt.cms.product.application.dto.product;

import com.vt.cms.product.domain.enums.SkuStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class SkuRequest {
  private Integer skuId;
  private String attribute;
  private String typeProduct;

  @NotBlank(message = "Ảnh SKU không được để trống")
  private String imageUrl;

  @NotBlank(message = "SKU không được để trống")
  private String skuCode;

  @NotNull
  @DecimalMin(value = "0.0", inclusive = false, message = "Giá phải lớn hơn 0")
  private BigDecimal price;

  @NotNull
  @Min(value = 1, message = "Số lượng tồn kho phải lớn hơn 0")
  private Integer stock;

  @NotBlank(message = "Cân nặng không được để trống")
  private String weightGram;

  @NotBlank(message = "Chiều cao không được để trống")
  private String lengthCm;

  @NotBlank(message = "Chiều rộng không được để trống")
  private String widthCm;

  @NotBlank(message = "Chiều cao  không được để trống")
  private String heightCm;

  @NotNull(message = "Trạng thái SKU không được để trống")
  private SkuStatus status;

  private String attrIndex;
  private Integer typeProductIndex;
}
