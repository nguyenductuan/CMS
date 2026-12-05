package com.vt.cms.warehouse.application.service.Impl;

import com.vt.cms.warehouse.application.dto.request.WarehouseRequest;
import com.vt.cms.warehouse.application.service.WarehouseService;
import com.vt.cms.warehouse.domain.entity.Warehouse;
import com.vt.cms.warehouse.domain.repository.WarehouseRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WarehouseServiceImpl implements WarehouseService {

  private final WarehouseRepository warehouseRepository;

  public WarehouseServiceImpl(WarehouseRepository warehouseRepository) {
    this.warehouseRepository = warehouseRepository;
  }

  @Transactional
  public void createWarehouse(WarehouseRequest request) {
    System.out.println("wahouse = " + request);
    boolean isFirstWarehouse = warehouseRepository.countDefaultWarehouse() == 0;

    boolean setDefault = Boolean.TRUE.equals(request.getAddress_is_default()) || isFirstWarehouse;
    //
    //    if (setDefault) {
    //      warehouseRepository.resetDefaultWarehouse();
    //    }

    request.setAddress_is_default(setDefault);

    int result = warehouseRepository.add(request, LocalDateTime.now());
    System.out.println("result = " + result);
    if (result <= 0) {
      throw new RuntimeException("Không thể tạo kho");
    }
  }

  public List<Warehouse> getWarehouses() {
    return warehouseRepository.getlistwahouse();
  }
}
