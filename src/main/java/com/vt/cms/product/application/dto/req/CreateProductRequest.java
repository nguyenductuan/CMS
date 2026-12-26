package com.vt.cms.product.application.dto.req;

import com.vt.cms.product.application.dto.product.*;
import com.vt.cms.product.domain.enums.ProductStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;

@Data
public class CreateProductRequest {
  @NotBlank(message = "Tên sản phẩm không được để trống")
  @Size(max = 255, message = "Tên sản phẩm không được quá 255 ký tự")
  private String name;

  private String description;
  private List<ImageRequest> images;
  private List<MediaRequest> medias;
  private List<AttributeRequest> attributes;
  private String attributesName;
  private List<TypeProductRequest> typeProducts;
  private String typeProductsName;

  @NotEmpty(message = "Sản phẩm phải có ít nhất một SKU")
  @Valid
  private List<SkuRequest> skus;

  private ProductStatus status;
}
