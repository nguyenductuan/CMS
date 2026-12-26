package com.vt.cms.product.application.validation;

import com.vt.cms.Exception.BusinessException;
import com.vt.cms.base.enums.MessageCode;
import com.vt.cms.product.application.dto.product.SkuRequest;
import com.vt.cms.product.application.dto.req.CreateProductRequest;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ProductRequestValidator {
  public void validate(CreateProductRequest request) {
    if (request == null)
      throw new BusinessException(MessageCode.THONG_TIN_SAN_PHAM_KHONG_DUOC_DE_TRONG);
    Set<String> codes = new HashSet<>();
    for (SkuRequest sku : request.getSkus()) {
      if (sku == null) throw new BusinessException(MessageCode.SKU_NOT_FOUND);
      if (sku.getSkuCode() == null || sku.getSkuCode().isBlank())
        throw new BusinessException(MessageCode.SKU_INVALID);
      if (sku.getStatus() == null) throw new BusinessException(MessageCode.SKU_NOT_IN_INVALID);
      String skuCode = sku.getSkuCode().trim();
      if (!codes.add(skuCode)) {
        throw new BusinessException(MessageCode.DUPLICATE_SKU_ID);
      }
      String[] dimensions = {
        sku.getWeightGram(), sku.getLengthCm(), sku.getWidthCm(), sku.getHeightCm()
      };

      for (String dimension : dimensions) {
        validateDimension(dimension);
      }
    }
  }

  private void validateDimension(String value) {
    try {
      if (value == null || new BigDecimal(value).compareTo(BigDecimal.ZERO) <= 0) {
        throw new BusinessException(MessageCode.SKU_INVALID);
      }
    } catch (NumberFormatException ex) {
      throw new BusinessException(MessageCode.SKU_INVALID, ex);
    }
  }
}
