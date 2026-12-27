package com.vt.cms.order.domain.repository;

import com.vt.cms.base.request.PageRequest;
import com.vt.cms.order.application.dto.response.OrderResponse;
import com.vt.cms.order.application.dto.response.OrderStatusCountDto;
import com.vt.cms.order.domain.entity.Order;
import com.vt.cms.order.domain.enums.OrderStatus;
import com.vt.cms.order.domain.enums.OrderSubStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OrderRepository {
  void updateCustomerReceivedAt(@Param("orderId") Integer orderId);

  int saveAll(List<Order> orders);

  int uploadOrderCancel(@Param("order") Order order);

  int uploadstatus(
      @Param("orderIds") List<Integer> orderId,
      @Param("orderStatus") OrderStatus orderStatus,
      @Param("orderSubStatus") OrderSubStatus orderSubStatus);

  Order getOrderById(@Param("orderId") Integer orderId);

  List<OrderResponse> listorder(PageRequest pagerequest);

  List<Order> getOrrderByCampaignId(Integer campaignId);

  List<OrderResponse> getOrderByIds(@Param("orderIds") List<Integer> orderIds);

  List<Order> getOrderByIdd(@Param("orderIds") List<Integer> orderIds);

  List<OrderStatusCountDto> countOrdersByStatus();

  int updateOrdersTrackingNumber(
      @Param("trackingNumber") String trackingNumber, @Param("orderId") Integer orderId);

  void updatetotalProductById(
      @Param("productId") Integer productId, @Param("quantity") Integer quantity);

  void inserttotalProductById(
      @Param("totalQuantity") Integer totalQuantity, @Param("productId") Integer productId);

  Order getproductStats(@Param("productId") Integer productId);

  void updateExpectedDelivery(
      @Param("orderIds") List<Integer> orderIds,
      @Param("expectedDeliveryTime") LocalDateTime expectedDeliveryTime);
}
