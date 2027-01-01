package com.vt.cms.product.domain.repository;

import com.vt.cms.base.request.PageRequest;
import com.vt.cms.product.application.dto.product.ProductSoldDto;
import com.vt.cms.product.application.dto.response.ProductBuyerResponse;
import com.vt.cms.product.application.dto.response.ProductResponse;
import com.vt.cms.product.domain.entity.Product;
import com.vt.cms.product.domain.entity.ProductDetail;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProductRepository {

  List<ProductSoldDto> getTotalSoldByProductIds(@Param("productIds") List<Integer> productIds);

  Integer getTotalSold(@Param("productId") Integer productId);

  ProductResponse detailProduct(@Param("productId") Integer productId);

  List<ProductResponse> listproduct(PageRequest request);

  long countproduct(PageRequest request);

  int insertProduct(Product product);

  int updateProduct(
      @Param("product") Product product, @Param("id") Integer id, @Param("userId") Integer userId);

  Product getProductById(@Param("id") Integer id);

  int approveProduct(@Param("product_id") Integer product_id, @Param("user_id") String user_id);

  int rejectProduct(
      @Param("id") Integer id,
      @Param("cancel_by") Integer userId,
      @Param("reason") String reason,
      @Param("role") String role);

  //  /** Xóa deleteproduct. Các tham số và giá trị trả về được mô tả bởi chữ ký phương thức. */
  int deleteproduct(@Param("productId") Integer productId, @Param("userId") Integer userId);

  /** Lấy danh sách listproduct. Các tham số và giá trị trả về được mô tả bởi chữ ký phương thức. */
  List<Product> listproduct(Integer productIds);

  /** Lấy dữ liệu getproduct. Các tham số và giá trị trả về được mô tả bởi chữ ký phương thức. */
  Product getproduct(Integer product_id, Integer campaign_id);

  /** Lấy dữ liệu getproduct1. Các tham số và giá trị trả về được mô tả bởi chữ ký phương thức. */
  ProductDetail getproduct1(Integer product_id, Integer campaign_id);

  Double getRating(Integer productId);

  List<ProductBuyerResponse> listProductHome();
}
