package com.vt.cms.product.application.service.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vt.cms.Exception.BusinessException;
import com.vt.cms.base.enums.MessageCode;
import com.vt.cms.product.application.dto.req.CreateProductRequest;
import com.vt.cms.product.domain.entity.Product;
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

  public void mapCommonFields(Product product, CreateProductRequest requets) {
    product.setName(requets.getName());
    product.setDescription(requets.getDescription());
    product.setStatus(requets.getStatus());
    product.setTypeProducts(toJson(requets.getTypeProducts()));
    product.setJsonAttributes(toJson(requets.getAttributes()));
    product.setJsonMedias(toJson(requets.getMedias()));
    //    product.setStock(requets.getStock());
    product.setJsonImages(toJson(requets.getImages()));
    product.setJsonAttributesName(requets.getAttributesName());
    product.setTypeProductsName(requets.getTypeProductsName());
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
