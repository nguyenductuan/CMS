package com.vt.cms.product.application.service.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vt.cms.Exception.BusinessException;
import com.vt.cms.base.enums.MessageCode;
import com.vt.cms.product.application.dto.req.CreateProductRequest;
import com.vt.cms.product.domain.entity.Product;
import com.vt.cms.product.domain.enums.ProductStatus;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ProductEntityMapper {
  private final ObjectMapper objectMapper;

  public ProductEntityMapper(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  public void mapCommonFields(Product product, CreateProductRequest request) {
    product.setName(request.getName());
    product.setDescription(request.getDescription());

    product.setStatus(ProductStatus.PENDING);
    product.setTypeProducts(toJson(request.getTypeProducts()));
    product.setJsonAttributes(toJson(request.getAttributes()));
    product.setJsonMedias(toJson(request.getMedias()));
    product.setJsonImages(toJson(request.getImages()));
    product.setJsonAttributesName(request.getAttributesName());
    product.setTypeProductsName(request.getTypeProductsName());
  }

  public Product toNewProduct(CreateProductRequest request, Integer userId, String role) {
    Product product = new Product();
    mapCommonFields(product, request);
    product.setCreatedByRole(role);
    product.setCreatedAt(LocalDateTime.now());
    product.setCreatedBy(userId.toString());
    return product;
  }

  public Product toUpdateProduct(CreateProductRequest request, Integer userId, String role) {
    Product product = new Product();
    mapCommonFields(product, request);
    product.setUpdatedAt(LocalDateTime.now());
    product.setUpdatedBy(userId.toString());
    return product;
  }

  private String toJson(Object value) {
    try {
      return objectMapper.writeValueAsString(value == null ? List.of() : value);
    } catch (JsonProcessingException ex) {
      log.error("Cannot serialize product request data", ex);
      throw new BusinessException(MessageCode.DU_LIEU_SAN_PHAM_KHONG_THE_CHUYEN_DOI_SANG_JSON, ex);
    }
  }
}
