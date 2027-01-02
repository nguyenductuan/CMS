package com.vt.cms.Log.application.service.Impl;

import com.vt.cms.Log.application.dto.ressponse.ActionLogResponse;
import com.vt.cms.Log.application.service.ActionLogService;
import com.vt.cms.Log.domain.entity.Actionlog;
import com.vt.cms.Log.domain.enums.RoleAction;
import com.vt.cms.Log.domain.repository.OrderActionLogRepository;
import com.vt.cms.order.domain.enums.OrderTrackingStatus;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ActionLogServiceImpl implements ActionLogService {
  private static final Map<OrderTrackingStatus, String> SHIPPING_ACTION_MAP =
      Map.ofEntries(
          Map.entry(OrderTrackingStatus.S103, "Đơn vị vận chuyển lấy hàng thành công"),
          Map.entry(OrderTrackingStatus.S200, "Đơn vị vận chuyển lấy hàng thành công"),
          Map.entry(OrderTrackingStatus.S101, "Đơn vị vận chuyển lấy hàng thất bại"),
          Map.entry(OrderTrackingStatus.S320, "Đơn vị vận chuyển đang giao hàng"),
          Map.entry(OrderTrackingStatus.S400, "Đơn vị vận chuyển đang giao hàng"),
          Map.entry(OrderTrackingStatus.S410, "Đơn vị vận chuyển đang giao hàng"),
          Map.entry(OrderTrackingStatus.S500, "Đơn vị vận chuyển đang giao hàng"),
          Map.entry(OrderTrackingStatus.S501, "Đã giao hàng"),
          Map.entry(OrderTrackingStatus.S507, "Đơn vị vận chuyển đang giao hàng"),
          Map.entry(OrderTrackingStatus.S508, "Đơn vị vận chuyển đang giao hàng"),
          Map.entry(OrderTrackingStatus.S509, "Đơn vị vận chuyển đang giao hàng"));
  private final OrderActionLogRepository orderActionLogRepository;

  public ActionLogServiceImpl(OrderActionLogRepository orderActionLogRepository) {
    this.orderActionLogRepository = orderActionLogRepository;
  }

  @Override
  public List<ActionLogResponse> listactionlog(Integer orderId) {
    return orderActionLogRepository.listactionlog(orderId);
  }

  @Override
  public void writelog(Integer orderId, OrderTrackingStatus status) {

    String action = SHIPPING_ACTION_MAP.get(status);
    RoleAction roleaction = roleaction(status);
    Actionlog orderActionLog = new Actionlog();
    orderActionLog.setOrderId(orderId);
    orderActionLog.setAction(action);
    orderActionLog.setRoleAction(roleaction);
    orderActionLog.setDescription(action);
    orderActionLogRepository.saveorder(orderActionLog);
  }

  public RoleAction roleaction(OrderTrackingStatus status) {
    if (status == OrderTrackingStatus.S103
        || status == OrderTrackingStatus.S104
        || status == OrderTrackingStatus.S200
        || status == OrderTrackingStatus.S500) {
      return RoleAction.SHIPPING_UNIT;
    }
    if (status == OrderTrackingStatus.S501) {
      return RoleAction.BUYER;
    } else {
      return RoleAction.SYSTEM;
    }
  }
}
