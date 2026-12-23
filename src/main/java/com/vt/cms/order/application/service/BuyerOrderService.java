package com.vt.cms.order.application.service;

import com.vt.cms.base.request.PageRequest;
import com.vt.cms.base.response.BaseResponse;
import com.vt.cms.base.response.PagingResponse;
import com.vt.cms.order.application.dto.request.CheckoutPreviewRequest;
import com.vt.cms.order.application.dto.request.CreateOrderRequest;
import com.vt.cms.order.application.dto.request.OrderCancelRequest;
import com.vt.cms.order.application.dto.request.OrderPrepareRequest;
import com.vt.cms.order.application.dto.response.*;
import com.vt.cms.order.domain.entity.Order;
import com.vt.cms.order.domain.enums.CancelSource;
import com.vt.cms.order.domain.enums.OrderStatus;
import com.vt.cms.order.domain.enums.OrderSubStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface BuyerOrderService {

  void prepareOrder(OrderPrepareRequest request, Integer userId);

  void uploadOrderStatus(
      List<Integer> orderId, OrderStatus orderStatus, OrderSubStatus orderSubStatus);

  BaseResponse<PagingResponse<List<OrderResponse>>> listOrder(PageRequest pagerequest);

  CheckoutPreviewResponse checkoutPreview(CheckoutPreviewRequest request);

  OrderCreateResponse createOrder(CreateOrderRequest orderRequest, Integer userId);

  List<OrderResponse> getOrderByIds(List<Integer> orderIds);

  void cancelorder(OrderCancelRequest request, Integer userId, CancelSource cancelSource);

  OrderDetailResponse orderdetail(Integer orderId);

  List<Order> getOrrderByCampaignId(Integer campaignId);

  void cancelOrders(List<OrderCancelRequest> items, CancelSource cancelSource, Integer userId);

  Map<OrderStatus, Integer> countOrdersByStatus();

  List<ShippingServicesResponse> getAvailableServices();

  void received(Integer orderId);

  void getupdateExpectedDelivery(List<Integer> orderIds, LocalDateTime expectedDeliveryTime);
}
