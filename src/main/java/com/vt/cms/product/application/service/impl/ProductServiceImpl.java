package com.vt.cms.product.application.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vt.cms.Exception.BusinessException;
import com.vt.cms.base.enums.MessageCode;
import com.vt.cms.base.request.PageInfo;
import com.vt.cms.base.request.PageRequest;
import com.vt.cms.base.response.BaseResponse;
import com.vt.cms.base.response.PagingResponse;
import com.vt.cms.campain.domain.repository.CampainProductRepository;
import com.vt.cms.product.application.dto.product.AttributeRequest;
import com.vt.cms.product.application.dto.product.SkuRequest;
import com.vt.cms.product.application.dto.product.TypeProductRequest;
import com.vt.cms.product.application.dto.req.CreateProductRequest;
import com.vt.cms.product.application.dto.response.ProductDetailResponse;
import com.vt.cms.product.application.dto.response.ProductResponse;
import com.vt.cms.product.application.dto.response.SkuResponse;
import com.vt.cms.product.application.service.ProductService;
import com.vt.cms.product.application.service.mapper.ProductEntityMapper;
import com.vt.cms.product.application.validation.ProductRequestValidator;
import com.vt.cms.product.domain.entity.Product;
import com.vt.cms.product.domain.entity.ProductDetail;
import com.vt.cms.product.domain.entity.Product_Sku;
import com.vt.cms.product.domain.enums.ProductStatus;
import com.vt.cms.product.domain.repository.ProductRepository;
import com.vt.cms.product.domain.repository.ProductSkuRepository;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

  private final ProductRepository productRepository;
  private final ObjectMapper objectMapper;
  private final ProductSkuRepository productSkuRepository;
  private final ProductRequestValidator productRequestValidator;
  private final ProductEntityMapper productEntityMapper;
  private final CampainProductRepository campainProductRepository;

  @Override
  @Transactional(rollbackFor = Exception.class)
  /** Thêm mới sản phẩm */
  public void addProduct(CreateProductRequest request, Integer userId, String role) {
    productRequestValidator.validate(request);
    log.info(
        "Create product started. name={}, skuCount={}",
        request.getName(),
        request.getSkus().size());
    Product product = productEntityMapper.toNewProduct(request, userId, role);
    int rows = productRepository.insertProduct(product);
    if (rows != 1 || product.getId() == null) {
      log.error(
          "Insert product failed. name={}, rows={}, generatedId={}",
          request.getName(),
          rows,
          product.getId());
      throw new BusinessException(MessageCode.CANNOT_CREATE_PRODUCT);
    }
    saveSkus(product.getId(), request.getSkus(), userId);
    log.info(
        "Create product completed. productId={}, skuCount={}",
        product.getId(),
        request.getSkus().size());
  }

  /** Thực hiện xử lý nghiệp vụ merge skus */
  private void mergeSkus(Integer productId, List<SkuRequest> requests, Integer userId) {
    Map<String, Product_Sku> existingByCode = new HashMap<>();
    for (Product_Sku existingSku : productSkuRepository.findByProductId(productId)) {
      if (existingSku.getSku_code() != null)
        existingByCode.put(existingSku.getSku_code(), existingSku);
    }
    for (SkuRequest request : requests) {
      Product_Sku existingSku = existingByCode.get(request.getSkuCode().trim());
      if (existingSku == null) {
        saveSkus(productId, List.of(request), userId);
        continue;
      }
      Product_Sku sku = mapSkuFields(productId, request);
      sku.setUpdated_at(LocalDateTime.now());
      sku.setUpdated_by(userId.toString());
      int rows = productSkuRepository.updateByProductIdAndSkuCode(sku);
      if (rows != 1) {
        log.error(
            "Update SKU failed. productId={}, skuCode={}, rows={}",
            productId,
            sku.getSku_code(),
            rows);
        throw new BusinessException(MessageCode.SKU_KHONG_HOP_LE);
      }
    }
  }

  // Kiểm tra quyền sở hữu sp của chính mình
  public void assertProductOwnership(Integer productId, String role, Integer userId) {
    Product product = productRepository.getProductById(productId);
    if (product == null) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    if (role == null
        || userId == null
        || product.getCreatedBy() == null
        || product.getCreatedByRole() == null) {
      throw new BusinessException(MessageCode.PRODUCT_FORBIDDEN);
    }

    boolean sameUser = product.getCreatedBy().trim().equals(String.valueOf(userId));

    boolean sameRole = product.getCreatedByRole().equalsIgnoreCase(role);

    if (!sameUser || !sameRole) {
      throw new BusinessException(MessageCode.PRODUCT_FORBIDDEN);
    }
  }

  private Product_Sku mapSkuFields(Integer productId, SkuRequest request) {
    Product_Sku sku = new Product_Sku();
    sku.setProduct_id(productId);
    sku.setSku_code(request.getSkuCode().trim());
    sku.setHeight_cm(request.getHeightCm());
    sku.setWidth_cm(request.getWidthCm());
    sku.setLength_cm(request.getLengthCm());
    sku.setWeight_gram(request.getWeightGram());
    sku.setType_product(request.getTypeProduct());
    sku.setStock(request.getStock());
    sku.setStatus(request.getStatus());
    sku.setPrice(request.getPrice());
    sku.setImage_url(request.getImageUrl());
    sku.setAttribute(request.getAttribute());
    return sku;
  }

  private void saveSkus(Integer productId, List<SkuRequest> requests, Integer userId) {
    for (SkuRequest request : requests) {
      Product_Sku sku = mapSkuFields(productId, request);
      sku.setCreated_by(userId.toString());
      sku.setCreated_at(LocalDateTime.now());
      try {
        int rows = productSkuRepository.inserproductsku(sku);

        if (rows != 1) {
          log.error(
              "Insert SKU failed. productId={}, skuCode={}, rows={}",
              productId,
              sku.getSku_code(),
              rows);
          throw new BusinessException(MessageCode.SKU_KHONG_HOP_LE);
        }

      } catch (DuplicateKeyException ex) {
        log.warn("Duplicate SKU code. productId={}, skuCode={}", productId, sku.getSku_code(), ex);

        throw new BusinessException(MessageCode.MA_SKU_DA_TON_TAI, ex);

      } catch (DataIntegrityViolationException ex) {
        log.error(
            "SKU insert violates database constraint. productId={}, skuCode={}",
            productId,
            sku.getSku_code(),
            ex);

        throw new BusinessException(MessageCode.SKU_KHONG_HOP_LE, ex);
      }
    }
  }

  @Override
  /** Thực hiện xử lý nghiệp vụ detail */
  public ProductResponse detail(Integer product_id) {
    ProductResponse product = productRepository.detailProduct(product_id);
    if (product == null) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    ProductResponse response = new ProductResponse();
    response.setId(product.getId());
    response.setName(product.getName());
    response.setDescription(product.getDescription());
    response.setStatus(product.getStatus());
    Product approverInfo = productRepository.getProductById(product_id);
    if (approverInfo != null) {
      response.setApproveBy(approverInfo.getApproveBy());
      response.setApproveByRole(approverInfo.getApproveByRole());
      response.setApprovedTime(approverInfo.getApprovedTime());
    }
    response.setCreatedAt(product.getCreatedAt());
    response.setUpdatedAt(product.getUpdatedAt());
    response.setIsDeleted(product.getIsDeleted());
    response.setCreatedBy(product.getCreatedBy());
    response.setJsonImages(product.getJsonImages());
    response.setJsonMedias(product.getJsonMedias());
    response.setUpdatedAt(product.getUpdatedAt());
    response.setSkuCount(product.getSkuCount());
    response.setTotalSolid(getTotalSold(product_id));
    response.setStock(product.getStock());
    response.setCancelBy(product.getCancelBy());
    response.setCancelByRole(product.getCancelByRole());
    response.setCancelAt(product.getCancelAt());
    response.setJsonAttributesName(product.getJsonAttributesName());
    response.setTypeProductsName(product.getTypeProductsName());
    response.setJsonAttributes(
        parseJson(product.getJsonAttributesRaw(), new TypeReference<List<AttributeRequest>>() {}));
    response.setTypeProducts(
        parseJson(product.getTypeProductsRaw(), new TypeReference<List<TypeProductRequest>>() {}));

    // ========================= SKU =========================
    List<Product_Sku> productSkus = productSkuRepository.findByProductId(product_id);
    List<SkuRequest> skus =
        productSkus.stream()
            .map(sku -> {
              SkuRequest request = new SkuRequest();
              request.setSkuCode(sku.getSku_code());
              request.setAttribute(sku.getAttribute());
              request.setTypeProduct(sku.getType_product());
              request.setImageUrl(sku.getImage_url());
              request.setWeightGram(sku.getWeight_gram());
              request.setWidthCm(sku.getWidth_cm());
              request.setHeightCm(sku.getHeight_cm());
              request.setLengthCm(sku.getLength_cm());
              request.setPrice(sku.getPrice());
              request.setStock(sku.getStock());
              request.setStatus(sku.getStatus());
              request.setAttribute(sku.getAttribute());
              request.setAttrIndex(sku.getAttrIndex());
              return request;
            })
            .toList();
    response.setSkus(skus);
    return response;
  }

  /** Thực hiện xử lý nghiệp vụ parse json. Các tham số và kết quả tuân theo chữ ký phương thức. */
  private <T> List<T> parseJson(String json, TypeReference<List<T>> typeReference) {
    if (json == null || json.trim().isEmpty()) {
      return new ArrayList<>();
    }
    try {
      return objectMapper.readValue(json, typeReference);

    } catch (JsonProcessingException e) {
      throw new RuntimeException("JSON sản phẩm không hợp lệ", e);
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  /* Chỉnh sửa sản phẩm */
  public void editproduct(Integer id, CreateProductRequest request, Integer userId, String role) {
    if (id == null || id <= 0) throw new BusinessException(MessageCode.ID_SAN_PHAM_KHONG_HOP_LE);
    productRequestValidator.validate(request);
    if (isCheckProductExists(id)) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    if (ischeckProductInCampain(id)) {
      throw new BusinessException(MessageCode.PRODUCT_UPDATE_IN_CAMPAIGN);
    }
    if (isCheckProductStatus(id)) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_UPDATE_STATUS);
    }
    // Kiểm tra sản phẩm có phải của chính mình không
    assertProductOwnership(id, role, userId);
    Product update = productEntityMapper.toUpdateProduct(request, userId, role);
    update.setUpdatedAt(LocalDateTime.now());
    update.setUpdatedBy(userId.toString());
    int rows = productRepository.updateProduct(update, id, userId);
    if (rows != 1) {
      log.error("Update product failed. productId={}, rows={}", id, rows);
      throw new BusinessException(MessageCode.UPDATE_PRODUCT_FAILED);
    }
    // Merge SKU theo sku_code để không vô tình xóa SKU đang được campaign tham chiếu.
    mergeSkus(id, request.getSkus(), userId);
    log.info(
        "Update product completed. productId={}, requestedSkuCount={}",
        id,
        request.getSkus().size());
  }

  /* Kiểm tra trạng thái sản phẩm */
  public boolean isCheckProductStatus(Integer productId) {
    Product existing = productRepository.getProductById(productId);
    if (existing == null) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    return (!ProductStatus.PENDING.equals(
        existing.getStatus())); // Fix không phải PENDING thì không được duyệt hoặc từ chối
  }

  /* Kiểm tra sự tồn tại của sản phẩm */
  public boolean isCheckProductExists(Integer productId) {
    Product existing = productRepository.getProductById(productId);
    return existing == null || productId == null || productId <= 0;
  }

  @Override
  // Danh sách sản phẩm
  public BaseResponse<PagingResponse<List<ProductResponse>>> listproduct(PageRequest request) {
    if (request == null) throw new BusinessException(MessageCode.PAGE_NOT_FOUND);
    if (request.getPageNo() == null || request.getPageNo() < 0)
      throw new BusinessException(MessageCode.PAGE_NO_MUST_BE_GREATER_THAN_OR_EQUAL_TO_0);
    if (request.getPageSize() == null || request.getPageSize() < 1 || request.getPageSize() > 100)
      throw new BusinessException(MessageCode.PAGE_SIZE_MUST_BE_BETWEEN_1_AND_100);
    List<ProductResponse> product = productRepository.listproduct(request);
    for (ProductResponse item : product) {
      item.setJsonAttributes(
          parseJson(item.getJsonAttributesRaw(), new TypeReference<List<AttributeRequest>>() {}));
      item.setTypeProducts(
          parseJson(item.getTypeProductsRaw(), new TypeReference<List<TypeProductRequest>>() {}));
      item.setTotalSolid(
          getTotalSold(item.getId())); // TODO: lỗi N+1 query nếu có n sp thì gọi n lần
    }
    // Lấy danh sách SKU cho từng sản phẩm
    for (ProductResponse item : product) {
      List<Product_Sku> productSkus = productSkuRepository.findByProductId(item.getId());

      List<SkuRequest> skus =
          productSkus.stream()
              .map(sku -> {
                SkuRequest skuRequest = new SkuRequest();
                skuRequest.setSkuCode(sku.getSku_code());
                skuRequest.setAttribute(sku.getAttribute());
                skuRequest.setTypeProduct(sku.getType_product());
                skuRequest.setImageUrl(sku.getImage_url());
                skuRequest.setPrice(sku.getPrice());
                skuRequest.setStock(sku.getStock());
                skuRequest.setWeightGram(sku.getWeight_gram());
                skuRequest.setLengthCm(sku.getLength_cm());
                skuRequest.setWidthCm(sku.getWidth_cm());
                skuRequest.setHeightCm(sku.getHeight_cm());
                skuRequest.setStatus(sku.getStatus());

                return skuRequest;
              })
              .toList();

      item.setSkus(skus);
    }
    long totalCount = productRepository.countproduct(request);
    long totalpage = (long) Math.ceil((double) totalCount / request.getPageSize());
    // page info
    PageInfo pageInfo = new PageInfo();
    pageInfo.setPageNo(request.getPageNo());
    pageInfo.setPageSize(request.getPageSize());
    pageInfo.setTotalCount(totalCount);
    pageInfo.setTotalPage(totalpage);
    // paging response
    PagingResponse<List<ProductResponse>> pagingResponse = new PagingResponse<>();
    pagingResponse.setPageInfo(pageInfo);
    pagingResponse.setData(product);
    // base response
    BaseResponse<PagingResponse<List<ProductResponse>>> response = new BaseResponse<>();
    response.setMessage("Successful!");
    response.setData(pagingResponse);
    return response;
  }

  @Override
  // Cập nhật trạng thái sp
  public void approvedProduct(Integer product_id, Integer userId) {

    if (isCheckProductExists(product_id)) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    if (isCheckProductStatus(product_id)) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_IN_APPROVAL);
    }
    int rows = productRepository.approveProduct(product_id, userId.toString());
    if (rows != 1) throw new BusinessException(MessageCode.PRODUCT_APPROVE_FAILED);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void rejectProduct(Integer product_id, Integer userId, String reason, String role) {

    if (isCheckProductExists(product_id)) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    if (isCheckProductStatus(product_id)) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_IN_REJECT);
    }
    int rows = productRepository.rejectProduct(product_id, userId, reason, role);

    if (rows != 1) {
      throw new BusinessException(MessageCode.PRODUCT_REJECT_FAILED);
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  /* Xóa sản phẩm */
  public void deleteProduct(Integer product_id, String role, Integer userId) {
    if (isCheckProductExists(product_id)) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    if (isCheckProductStatus(product_id)) {
      throw new BusinessException(MessageCode.CHI_DUOC_XOA_SAN_PHAM_DANG_CHO_DUYET);
    }
    if (ischeckProductInCampain(product_id)) {
      throw new BusinessException(MessageCode.KHONG_THE_XOA_SAN_PHAM_DANG_THAM_GIA_CAMPAGIN);
    }
    // Kiểm tra xem sản phẩm có phải của chính mình tạo không
    assertProductOwnership(product_id, role, userId);
    int rows = productRepository.deleteproduct(product_id, userId);
    if (rows != 1) {
      log.warn(
          "Delete product rejected: not found/already deleted. productId={}, rows={}",
          product_id,
          rows);
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    int skuRows = productSkuRepository.softDeleteByProductId(product_id);
    log.info("Delete product completed. productId={}, deletedSkuCount={}", product_id, skuRows);
  }

  public boolean ischeckProductInCampain(Integer productId) {
    if (campainProductRepository.existsAssociationByProductId(productId)) {
      return true;
    }
    return false;
  }

  @Override
  public ProductDetailResponse product_detail(Integer product_id, Integer campaign_id) {
    ProductDetail product = productRepository.getproduct1(product_id, campaign_id);
    if (product == null) {
      return null;
    }
    ProductDetailResponse response = new ProductDetailResponse();
    response.setName(product.getName());
    response.setId(product.getId());
    response.setCampaignEndAt(product.getCampaignEndAt());
    response.setDescription(product.getDescription());
    response.setCampaignStartAt(product.getCampaignStartAt());
    response.setCampaignId(product.getCampaignId());
    response.setCampaignCode(
        product.getCampaignId() == null ? null : "CMP-" + product.getCampaignId());
    response.setCampaignName(product.getCampaignName());
    response.setCampaignDescription(product.getCampaignDescription());
    response.setCampaignDiscount(product.getCampaignDiscount());
    response.setStatus(product.getStatus());
    response.setTypeProductsName(product.getTypeProductsName());
    response.setAttributesName(product.getAttributesName());
    response.setSkus(parseJson(product.getSkus(), new TypeReference<List<SkuResponse>>() {}));
    response.setCampaignStatus(product.getCampaignStatus());
    response.setRatingAvg(getProductRating(product_id));
    response.setTotalSold(getTotalSold(product_id));
    response.setCreateAt(product.getCreateAt());

    if (product.getSkus() != null && !product.getSkus().isBlank()) {

      List<SkuResponse> skus =
          parseJson(product.getSkus(), new TypeReference<List<SkuResponse>>() {});

      skus.stream()
          .filter(sku -> sku.getPriceDiscountCampaign() != null)
          .min(Comparator.comparing(SkuResponse::getPriceDiscountCampaign))
          .ifPresent(minPriceSku -> {
            response.setPriceCampaign(minPriceSku.getPriceCampaign());
            response.setPriceDiscountCampaign(minPriceSku.getPriceDiscountCampaign());
          });
    }

    return response;
  }

  public Double getProductRating(Integer productId) {
    return productRepository.getRating(productId);
  }

  public int getTotalSold(Integer productId) {
    Integer totalSold = productRepository.getTotalSold(productId);
    return totalSold != null ? totalSold : 0;
  }
}
