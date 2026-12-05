package com.vt.cms.warehouse.application.service;

import com.vt.cms.warehouse.application.dto.request.WarehouseRequest;
import com.vt.cms.warehouse.domain.entity.Warehouse;
import java.util.List;

public interface WarehouseService {
  void createWarehouse(WarehouseRequest request);

  List<Warehouse> getWarehouses();
}
