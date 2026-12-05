package com.vt.cms.warehouse.api;

import com.vt.cms.base.response.APIRessponse;
import com.vt.cms.warehouse.application.dto.request.WarehouseRequest;
import com.vt.cms.warehouse.application.service.WarehouseService;
import com.vt.cms.warehouse.domain.entity.Warehouse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/warehouses")
@SecurityRequirement(name = "bearerAuth")
public class WarehouseController {
  private final WarehouseService warehouseService;

  public WarehouseController(WarehouseService warehouseService) {
    this.warehouseService = warehouseService;
  }

  @GetMapping("/list")
  public ResponseEntity<List<Warehouse>> getWarehouses() {
    return ResponseEntity.ok(warehouseService.getWarehouses());
  }

  @PostMapping("/add")
  public ResponseEntity<APIRessponse> createWarehouse(
      @Valid @RequestBody WarehouseRequest request) {
    warehouseService.createWarehouse(request);
    return ResponseEntity.ok(new APIRessponse(200, "Tạo kho thành công"));
  }
}
