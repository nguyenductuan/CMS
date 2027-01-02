package com.vt.cms.Log.application.service;

import com.vt.cms.Log.application.dto.ressponse.ActionLogResponse;
import com.vt.cms.order.domain.enums.OrderTrackingStatus;
import java.util.List;

public interface ActionLogService {
  List<ActionLogResponse> listactionlog(Integer orderId);

  void writelog(Integer orderIds, OrderTrackingStatus orderstatus);
}
