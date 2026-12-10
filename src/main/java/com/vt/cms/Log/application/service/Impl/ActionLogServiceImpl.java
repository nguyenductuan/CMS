package com.vt.cms.Log.application.service.Impl;


public class ActionLogServiceImpl {
  //  private static final Map<OrderTrackingStatus, String> SHIPPING_ACTION_MAP =
  //      Map.ofEntries(
  //          Map.entry(OrderTrackingStatus.S103, "Đơn vị vận chuyển lấy hàng thành công"),
  //          Map.entry(OrderTrackingStatus.S104, "Đơn vị vận chuyển lấy hàng thành công"),
  //          Map.entry(OrderTrackingStatus.S101, "Đơn vị vận chuyển lấy hàng thất bại"),
  //          Map.entry(OrderTrackingStatus.S320, "Đơn vị vận chuyển đang giao hàng"),
  //          Map.entry(OrderTrackingStatus.S400, "Đơn vị vận chuyển đang giao hàng"),
  //          Map.entry(OrderTrackingStatus.S410, "Đơn vị vận chuyển đang giao hàng"),
  //          Map.entry(OrderTrackingStatus.S500, "Đơn vị vận chuyển đang giao hàng"),
  //          Map.entry(OrderTrackingStatus.S506, "Đơn vị vận chuyển đang giao hàng"),
  //          Map.entry(OrderTrackingStatus.S507, "Đơn vị vận chuyển đang giao hàng"),
  //          Map.entry(OrderTrackingStatus.S508, "Đơn vị vận chuyển đang giao hàng"),
  //          Map.entry(OrderTrackingStatus.S509, "Đơn vị vận chuyển đang giao hàng"),
  //          Map.entry(OrderTrackingStatus.S505, "Đơn hàng giao không thành công"));
  //
  //  private void writeLogShipping(Long orderId, OrderTrackingStatus status, boolean isReturnOrder)
  // {
  //    String action = SHIPPING_ACTION_MAP.get(status);
  //    if (isReturnOrder) {
  //      if (status == OrderTrackingStatus.S200) {
  //        action = "Đơn vị vận chuyển lấy hàng hoàn thành công";
  //      } else if (status == OrderTrackingStatus.S102) {
  //        action = "Đơn vị vận chuyển lấy hàng hoàn thất bại";
  //      } else if (status == OrderTrackingStatus.S500) {
  //        action = "Đơn vị vận chuyển đang giao hàng";
  //      } else if (status == OrderTrackingStatus.S501) {
  //        action = "Đơn vị vận chuyển giao hàng hoàn thành công";
  //      } else if (status == OrderTrackingStatus.S503) {
  //        action = "Đơn vị vận chuyển giao hàng hoàn thất bại - tiêu hủy";
  //      } else if (status == OrderTrackingStatus.S506) {
  //        action = "Đơn vị vận chuyển giao hàng hoàn thất bại - lưu kho";
  //      }
  //    } else {
  //      if (status == OrderTrackingStatus.S501) {
  //        action = "Giao hàng thành công";
  //      }
  //    }
  //    log.info("writeLogShippingStatus: {}", status);
  //    log.info("writeLogShippingAction: {}", action);
  //    if (action != null) {
  //      if (status == OrderTrackingStatus.S101) {
  //        orderRepository
  //            .findById(orderId)
  //            .ifPresent(order -> {
  //              order.setTypePersonCancel(TypePersonCancel.SHIPPING_UNIT);
  //              order.setCancelReason(status.getBuyerMsg());
  //              if (order.getCancelAt() == null) {
  //                order.setCancelAt(LocalDateTime.now());
  //              }
  //              orderRepository.save(order);
  //            });
  //      }
  //      orderActionSendLog.sendOrderActionLog(
  //          OrderActionLogEvent.builder()
  //              .orderId(orderId)
  //              .createdAt(LocalDateTime.now())
  //              .roleAction(getRoleAction(status))
  //              .action(action)
  //              .description(action)
  //              .build());
  //    }
  //  }
  //
  //  public RoleAction getRoleAction(OrderTrackingStatus status) {
  //    if (status == OrderTrackingStatus.S103
  //        || status == OrderTrackingStatus.S104
  //        || status == OrderTrackingStatus.S320
  //        || status == OrderTrackingStatus.S400
  //        || status == OrderTrackingStatus.S410
  //        || status == OrderTrackingStatus.S500
  //        || status == OrderTrackingStatus.S501
  //        || status == OrderTrackingStatus.S503
  //        || status == OrderTrackingStatus.S506
  //        || status == OrderTrackingStatus.S507
  //        || status == OrderTrackingStatus.S508
  //        || status == OrderTrackingStatus.S509
  //        || status == OrderTrackingStatus.S505
  //        || status == OrderTrackingStatus.S101
  //        || status == OrderTrackingStatus.S102
  //        || status == OrderTrackingStatus.S200) {
  //      return RoleAction.SHIPPING_UNIT;
  //    }
  //    return RoleAction.SYSTEM;
  //  }
  //
  //  @Override
  //  public void createOrderTracking(List<Long> orderIds, OrderTrackingStatus status) {
  //    if (CollectionUtils.isEmpty(orderIds)) {
  //      return;
  //    }
  //
  //    List<OrderTracking> orderTrackings =
  //        orderIds.stream().map(id -> buildInitialTracking(id, status)).toList();
  //
  //    orderTrackingRepository.saveAll(orderTrackings);
  //  }
  //
  //  @Override
  //  public void createOrderTracking(
  //      List<Long> orderIds, OrderTrackingStatus status, String buyerMsg) {
  //    if (CollectionUtils.isEmpty(orderIds)) {
  //      return;
  //    }
  //
  //    List<OrderTracking> orderTrackings =
  //        orderIds.stream()
  //            .map(id ->
  //                OrderTracking.builder()
  //                    .orderId(id)
  //                    .orderTrackingStatus(status)
  //                    .buyerMsg(
  //                        StringUtils.isNotBlank(buyerMsg)
  //                            ? buyerMsg
  //                            : (status != null ? status.getBuyerMsg() : null))
  //                    .build())
  //            .toList();
  //
  //    orderTrackingRepository.saveAll(orderTrackings);
  //  }
}
