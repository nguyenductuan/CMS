package com.vt.cms.order.domain.repository;

import com.vt.cms.order.domain.entity.OrderTracking;
import com.vt.cms.order.domain.enums.EvtpOrderStatus;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OrderTrackingRepository {
  void saveAll(@Param("list") List<OrderTracking> orderTracking);

  int createtracking(@Param("orderIds") List<OrderTracking> orderTracking);

  int createtracking1(
      @Param("orderId") Integer orderId,
      @Param("evtpstatus") EvtpOrderStatus evtpstatus,
      @Param("status") Integer status,
      @Param("orderNumber") String OrderNumber,
      @Param("buyer_msg") String buyer_msg);
}
