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
import com.vt.cms.product.application.dto.product.ProductSoldDto;
import com.vt.cms.product.application.dto.product.SkuRequest;
import com.vt.cms.product.application.dto.product.TypeProductRequest;
import com.vt.cms.product.application.dto.req.CreateProductRequest;
import com.vt.cms.product.application.dto.response.ProductBuyerResponse;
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
import java.util.stream.Collectors;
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
  public int addProduct(CreateProductRequest request, Integer userId, String role) {
    if (userId == null) throw new BusinessException(MessageCode.UNAUTHORIZED);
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
    return product.getId();
  }

  /** Thực hiện xử lý nghiệp vụ merge skus */
  private void mergeSkus(Integer productId, List<SkuRequest> requests, Integer userId) {
    Map<String, Product_Sku> existingByCode = new HashMap<>();
    for (Product_Sku existingSku : productSkuRepository.findByProductId(productId)) {
      if (existingSku.getSku_code() != null)
        existingByCode.put(existingSku.getSku_code(), existingSku);
    }
    Set<String> requestSkuCodes = new HashSet<>(); // Lưu danh sách SKu Fe gửi lên
    LocalDateTime now = LocalDateTime.now();
    for (SkuRequest request : requests) {
      requestSkuCodes.add(request.getSkuCode()); // thêm vào danh sách
      Product_Sku existingSku = existingByCode.get(request.getSkuCode());
      if (existingSku == null) {
        saveSkus(productId, List.of(request), userId);
        continue;
      }
      Product_Sku sku = mapSkuFields(productId, request);
      sku.setUpdated_at(now);
      sku.setUpdated_by(userId.toString());
      int rows = productSkuRepository.updateByProductIdAndSkuCode(sku);
      if (rows != 1) {
        throw new BusinessException(MessageCode.SKU_INVALID);
      }
    }
    // Xóa những bản ghi không cso trong danh sách FE gửi lên
    for (Product_Sku existingSku : existingByCode.values()) {
      if (!requestSkuCodes.contains(existingSku.getSku_code())) {
        productSkuRepository.updateIsDeleteByProductIdAndSkuCode(
            productId, existingSku.getSku_code(), 1, userId.toString());
      }
    }
  }

  // Kiểm tra quyền sở hữu sp của chính mình
  public void assertProductOwnership(Product product, String role, Integer userId) {
    if (product == null) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    if (role == null || userId == null || product.getCreatedBy() == null) {
      throw new BusinessException(MessageCode.PRODUCT_FORBIDDEN);
    }
    boolean sameUser = product.getCreatedBy().trim().equals(String.valueOf(userId));
    if (!sameUser) {
      throw new BusinessException(MessageCode.PRODUCT_FORBIDDEN);
    }
  }

  private Product_Sku mapSkuFields(Integer productId, SkuRequest request) {
    Product_Sku sku = new Product_Sku();
    sku.setProduct_id(productId);
    sku.setSku_code(request.getSkuCode().trim().toUpperCase(Locale.ROOT));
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
    LocalDateTime now = LocalDateTime.now();
    for (SkuRequest request : requests) {
      Product_Sku sku = mapSkuFields(productId, request);
      sku.setCreated_by(userId.toString());
      sku.setCreated_at(now);
      try {
        int rows = productSkuRepository.insertProductSku(sku);
        if (rows != 1) {
          log.error(
              "Insert SKU failed. productId={}, skuCode={}, rows={}",
              productId,
              sku.getSku_code(),
              rows);
          throw new BusinessException(MessageCode.SKU_INVALID);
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
        throw new BusinessException(MessageCode.SKU_INVALID, ex);
      }
    }
  }

  @Override
  /** Thực hiện xử lý nghiệp vụ detail */
  public ProductResponse detail(Integer productId) {
    ProductResponse product = productRepository.detailProduct(productId);
    if (product == null) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    ProductResponse response = new ProductResponse();
    response.setId(product.getId());
    response.setName(product.getName());
    response.setDescription(product.getDescription());
    response.setStatus(product.getStatus());
    Product approverInfo = productRepository.getProductById(productId);
    if (approverInfo != null) {
      response.setApproveBy(approverInfo.getApproveBy());
      response.setApproveByRole(approverInfo.getApproveByRole());
      response.setApprovedTime(approverInfo.getApprovedTime());
    }
    response.setCreatedAt(product.getCreatedAt());
    response.setCancelReason(product.getCancelReason());
    response.setUpdatedAt(product.getUpdatedAt());
    response.setIsDeleted(product.getIsDeleted());
    response.setCreatedBy(product.getCreatedBy());
    response.setJsonImages(product.getJsonImages());
    response.setJsonMedias(product.getJsonMedias());
    response.setUpdatedAt(product.getUpdatedAt());
    response.setSkuCount(product.getSkuCount());
    response.setTotalSolid(getTotalSold(productId));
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
    response.setSkus(getSkusByProductId(productId));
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
  public void editProduct(Integer id, CreateProductRequest request, Integer userId, String role) {
    if (id == null || id <= 0) throw new BusinessException(MessageCode.ID_SAN_PHAM_KHONG_HOP_LE);
    productRequestValidator.validate(request);
    Product product = productRepository.getProductById(id);
    if (isProductExists(product)) throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    if (isProductInCampaign(product))
      throw new BusinessException(MessageCode.PRODUCT_UPDATE_IN_CAMPAIGN);
    if (isProductStatus(product))
      throw new BusinessException(MessageCode.PRODUCT_NOT_UPDATE_STATUS);
    // Kiểm tra sản phẩm có phải của chính mình không
    assertProductOwnership(product, role, userId);
    Product update = productEntityMapper.toUpdateProduct(request, userId);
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
  public boolean isProductStatus(Product product) {
    if (product == null) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    return (!ProductStatus.PENDING.equals(
        product.getStatus())); // Fix không phải PENDING thì không được duyệt hoặc từ chối
  }

  /* Kiểm tra sự tồn tại của sản phẩm */
  public boolean isProductExists(Product product) {
    return product == null || product.getId() == null || product.getId() <= 0;
  }

  // Hàm lấy danh sách SKU của 1 sản phẩm
  public List<SkuRequest> getSkusByProductId(Integer productId) {
    List<Product_Sku> productSkus = productSkuRepository.findByProductId(productId);
    List<SkuRequest> skus =
        productSkus.stream()
            .map(sku -> {
              SkuRequest request = new SkuRequest();
              request.setSkuId(sku.getId());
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
              request.setAttrIndex(sku.getAttrIndex());
              return request;
            })
            .toList();
    return skus;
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

    // Lấy danh sách ID sản phẩm
    List<Integer> productIds = product.stream().map(ProductResponse::getId).toList();

    // Query tổng số lượng bán một lần

    Map<Integer, Integer> totalSoldMap = new HashMap<>();

    if (!productIds.isEmpty()) {
      totalSoldMap =
          productRepository.getTotalSoldByProductIds(productIds).stream()
              .collect(
                  Collectors.toMap(ProductSoldDto::getProductId, ProductSoldDto::getTotalSold));
    }

    for (ProductResponse item : product) {
      item.setJsonAttributes(
          parseJson(item.getJsonAttributesRaw(), new TypeReference<List<AttributeRequest>>() {}));
      item.setTypeProducts(
          parseJson(item.getTypeProductsRaw(), new TypeReference<List<TypeProductRequest>>() {}));
      //      item.setTotalSolid(
      //          getTotalSold(item.getId())); // TODO: lỗi N+1 query nếu có n sp thì gọi n lần
      item.setTotalSolid(totalSoldMap.getOrDefault(item.getId(), 0));
    }
    // Lấy danh sách SKU cho từng sản phẩm
    for (ProductResponse item : product) {
      item.setSkus(getSkusByProductId(item.getId()));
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
  public void approvedProduct(Integer productId, Integer userId) {
    Product product = productRepository.getProductById(productId);
    if (isProductExists(product)) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    if (isProductStatus(product)) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_IN_APPROVAL);
    }
    int rows = productRepository.approveProduct(productId, userId.toString());
    if (rows != 1) throw new BusinessException(MessageCode.PRODUCT_APPROVE_FAILED);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void rejectProduct(Integer productId, Integer userId, String reason, String role) {
    Product product = productRepository.getProductById(productId);
    if (isProductExists(product)) throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    if (isProductStatus(product)) throw new BusinessException(MessageCode.PRODUCT_NOT_IN_REJECT);
    int rows = productRepository.rejectProduct(productId, userId, reason, role);
    if (rows != 1) throw new BusinessException(MessageCode.PRODUCT_REJECT_FAILED);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  /* Xóa sản phẩm */
  public void deleteProduct(Integer productId, String role, Integer userId) {

    Product product = productRepository.getProductById(productId);
    if (isProductExists(product)) {
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    if (isProductStatus(product)) {
      throw new BusinessException(MessageCode.CHI_DUOC_XOA_SAN_PHAM_DANG_CHO_DUYET);
    }
    if (isProductInCampaign(product)) {
      throw new BusinessException(MessageCode.KHONG_THE_XOA_SAN_PHAM_DANG_THAM_GIA_CAMPAGIN);
    }
    // Kiểm tra xem sản phẩm có phải của chính mình tạo không
    assertProductOwnership(product, role, userId);
    int rows = productRepository.deleteproduct(productId, userId);
    if (rows != 1) {
      log.warn(
          "Delete product rejected: not found/already deleted. productId={}, rows={}",
          productId,
          rows);
      throw new BusinessException(MessageCode.PRODUCT_NOT_FOUND);
    }
    int skuRows = productSkuRepository.softDeleteByProductId(productId);
    log.info("Delete product completed. productId={}, deletedSkuCount={}", productId, skuRows);
  }

  public boolean isProductInCampaign(Product product) {
    if (campainProductRepository.existsAssociationByProductId(product.getId())) {
      return true;
    }
    return false;
  }

  @Override
  public ProductDetailResponse product_detail(Integer product_id, Integer campaign_id) {
    ProductDetail product = productRepository.getproduct1(product_id, campaign_id);
    System.out.println("product123: " + product);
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

  @Override
  public List<ProductBuyerResponse> listProductHome() {
    return productRepository.listProductHome();
  }

  public Double getProductRating(Integer productId) {
    return productRepository.getRating(productId);
  }

  public int getTotalSold(Integer productId) {
    Integer totalSold = productRepository.getTotalSold(productId);
    return totalSold != null ? totalSold : 0;
  }
}
