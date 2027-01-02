package com.vt.cms.Log.api;

import com.vt.cms.Log.application.dto.ressponse.ActionLogResponse;
import com.vt.cms.Log.application.service.ActionLogService;
import io.swagger.v3.oas.annotations.Parameter;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("v1/log")
public class ActionLogController {
  private final ActionLogService actionLogService;

  public ActionLogController(ActionLogService actionLogService) {
    this.actionLogService = actionLogService;
  }

  @GetMapping("/{order_id}")
  public List<ActionLogResponse> actionlog(@Parameter Integer orderId) {
    return actionLogService.listactionlog(orderId);
  }
}
