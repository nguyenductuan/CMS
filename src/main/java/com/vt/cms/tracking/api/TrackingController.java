package com.vt.cms.tracking.api;

import com.vt.cms.tracking.application.dto.response.TrackingRessponse;
import com.vt.cms.tracking.application.service.TrackingService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("v1/tracking")
public class TrackingController {
  final TrackingService trackingService;

  public TrackingController(TrackingService trackingService) {
    this.trackingService = trackingService;
  }

  @GetMapping("/{order_id}")
  public List<TrackingRessponse> trackinglist(Integer orderId) {
    return trackingService.listtracking(orderId);
  }
}
