package com.vt.cms.warehouse.domain.repository;

import com.vt.cms.warehouse.application.dto.request.WarehouseRequest;
import com.vt.cms.warehouse.domain.entity.Warehouse;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface WarehouseRepository {
  // Kiểm tra kho mặc định đang tồn tại
  int countDefaultWarehouse();

  // Bỏ mặc định tất cả kho hiện tại
  int resetDefaultWarehouse();

  // Lấy danh sách kho đang hoạt động
  List<Warehouse> getlistwahouse();

  // Tạo kho mới
  int add(
      @Param("warehouse") WarehouseRequest warehouse, @Param("createdAt") LocalDateTime createdAt);
}
