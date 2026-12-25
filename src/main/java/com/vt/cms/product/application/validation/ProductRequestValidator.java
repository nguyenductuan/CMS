package com.vt.cms.product.application.validation;

import com.vt.cms.Exception.BusinessException;
import com.vt.cms.base.enums.MessageCode;
import com.vt.cms.product.application.dto.product.SkuRequest;
import com.vt.cms.product.application.dto.req.CreateProductRequest;
import com.vt.cms.product.domain.enums.ProductStatus;
import com.vt.cms.product.domain.enums.SkuStatus;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ProductRequestValidator {
  public void validate(CreateProductRequest request) {
    if (request == null)
      throw new BusinessException(MessageCode.THONG_TIN_SAN_PHAM_KHONG_DUOC_DE_TRONG);
    if (request.getName() == null || request.getName().isBlank())
      throw new BusinessException(MessageCode.TEN_SAN_PHAM_KHONG_DUOC_DE_TRONG);
    if (request.getName().length() > 255)
      throw new BusinessException(MessageCode.PRODUCT_MAX_LENGTH);
    if (request.getSkus() == null || request.getSkus().isEmpty())
      throw new BusinessException(MessageCode.SAN_PHAM_PHAI_CO_IT_NHAT_MOT_SKU);
    if (request.getStatus() != ProductStatus.PENDING)
      throw new BusinessException(MessageCode.PRODUCT_NOT_IN_CREATED);

    Set<String> codes = new HashSet<>();
    for (SkuRequest sku : request.getSkus()) {
      // check trong danh sách gửi lên
      if (sku == null) throw new BusinessException(MessageCode.THONG_TIN_SKU_KHONG_DUOC_DE_TRONG);
      if (sku.getStatus() != SkuStatus.ACTIVE && sku.getStatus() != SkuStatus.INACTIVE)
        throw new BusinessException(MessageCode.SKU_NOT_IN_CREATED);
      if (!codes.add(sku.getSkuCode()))
        throw new BusinessException(MessageCode.MA_SKU_BI_TRUNG_TRONG_REQUEST);
      if (sku.getPrice() == null || sku.getPrice().compareTo(BigDecimal.ZERO) <= 0)
        throw new BusinessException(MessageCode.GIA_SKU_PHAI_LON_HON_0);
      if (sku.getStock() == null || sku.getStock() < 0)
        throw new BusinessException(MessageCode.TON_KHO_SKU_PHAI_0);
      // Check skuCode
      String skuCode = sku.getSkuCode();

      if (skuCode == null || skuCode.isBlank()) {
        throw new BusinessException(MessageCode.SKU_KHONG_HOP_LE);
      }

      skuCode = skuCode.trim();

      if (!codes.add(skuCode)) {
        throw new BusinessException(MessageCode.MA_SKU_BI_TRUNG_TRONG_REQUEST);
      }
      if (sku.getImageUrl() == null || sku.getImageUrl().isBlank())
        throw new BusinessException(MessageCode.ANH_SKU_KHONG_DUOC_DE_TRONG);
      validateDimension(sku.getWeightGram());
      validateDimension(sku.getLengthCm());
      validateDimension(sku.getWidthCm());
      validateDimension(sku.getHeightCm());
    }
    //
    //    if (request.getStock() == null || request.getStock() != totalSkuStock)
    //      throw new BusinessException(MessageCode.STOCK_INVALID);
  }

  private void validateDimension(String value) {
    if (value == null || value.isBlank()) throw new BusinessException(MessageCode.THIEU);
    try {
      if (new BigDecimal(value).compareTo(BigDecimal.ZERO) <= 0)
        throw new BusinessException(MessageCode.SKU_INFO);
    } catch (NumberFormatException ex) {
      throw new BusinessException(MessageCode.SKU_INFO, ex);
    }
  }
}
