package com.vt.cms.order.domain.repository;

import com.vt.cms.order.application.dto.response.ShippingServicesResponse;
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ShippingRepository {
  /** Lấy dữ liệu get shipping. Các tham số và giá trị trả về được mô tả bởi chữ ký phương thức. */
  List<ShippingServicesResponse> getAvailableServices();

  BigDecimal getShippingFeeByServiceCode(String serviceCode);
}
