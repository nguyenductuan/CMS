package com.vt.cms.order.application.service.impl;

import com.vt.cms.Exception.BusinessException;
import com.vt.cms.Log.application.service.ActionLogService;
import com.vt.cms.Log.domain.entity.Actionlog;
import com.vt.cms.Log.domain.enums.RoleAction;
import com.vt.cms.Log.domain.repository.OrderActionLogRepository;
import com.vt.cms.base.enums.MessageCode;
import com.vt.cms.base.request.PageInfo;
import com.vt.cms.base.request.PageRequest;
import com.vt.cms.base.response.BaseResponse;
import com.vt.cms.base.response.PagingResponse;
import com.vt.cms.campain.application.dto.response.CampaignProductResponse;
import com.vt.cms.campain.application.dto.response.CampainResponse;
import com.vt.cms.campain.application.service.port.CampaignProductPort;
import com.vt.cms.campain.domain.enity.CampainProduct;
import com.vt.cms.campain.domain.repository.CampainProductRepository;
import com.vt.cms.campain.domain.repository.CampainRepository;
import com.vt.cms.order.application.dto.request.*;
import com.vt.cms.order.application.dto.response.*;
import com.vt.cms.order.application.service.BuyerOrderService;
import com.vt.cms.order.application.service.port.CampaignPort;
import com.vt.cms.order.domain.entity.Order;
import com.vt.cms.order.domain.entity.OrderItem;
import com.vt.cms.order.domain.entity.OrderTracking;
import com.vt.cms.order.domain.enums.*;
import com.vt.cms.order.domain.repository.*;
import com.vt.cms.payment.domain.enums.PaymentMethod;
import com.vt.cms.product.application.dto.response.SkuResponse;
import com.vt.cms.product.domain.entity.Product_Sku;
import com.vt.cms.product.domain.repository.ProductRepository;
import com.vt.cms.product.domain.repository.ProductSkuRepository;
import com.vt.cms.tracking.application.service.TrackingService;
import com.vt.cms.viettelmock.client.ViettelPostMockClient;
import com.vt.cms.viettelmock.dto.MockCreateShipmentRequest;
import com.vt.cms.viettelmock.dto.MockShipmentResponse;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class BuyerOrderServiceImpl implements BuyerOrderService {

  final OrderTrackingRepository orderTrackingRepository;
  final ShippingRepository shippingRepository;
  final ActionLogService actionLogService;
  private final CampaignProductPort campaignProductPort;
  private final CampaignPort campaignPort;
  private final ProductSkuRepository productSkuRepository;
  private final CampainRepository campainRepository;
  private final CampainProductRepository campainProductRepository;
  private final ProductRepository productRepository;
  private final OrderActionLogRepository orderActionLogRepository;
  private final OrderRepository orderRepository;
  private final OrderItemRepository orderItemRepository;
  private final TrackingService trackingService;
  private final ViettelPostMockClient viettelPostMockClient;

  public BuyerOrderServiceImpl(
      OrderTrackingRepository orderTrackingRepository,
      ShippingRepository shippingRepository,
      ActionLogService actionLogService,
      CampaignProductPort campaignProductPort,
      CampaignPort campaignPort,
      ProductSkuRepository productSkuRepository,
      CampainRepository campainRepository,
      CampainProductRepository campainProductRepository,
      ProductRepository productRepository,
      OrderActionLogRepository orderActionLogRepository,
      OrderRepository orderRepository,
      OrderItemRepository orderItemRepository,
      TrackingService trackingService,
      TrackingService trackingService1,
      ViettelPostMockClient viettelPostMockClient) {
    this.orderTrackingRepository = orderTrackingRepository;
    this.shippingRepository = shippingRepository;
    this.actionLogService = actionLogService;
    this.campaignProductPort = campaignProductPort;
    this.campaignPort = campaignPort;
    this.productSkuRepository = productSkuRepository;
    this.campainRepository = campainRepository;
    this.campainProductRepository = campainProductRepository;
    this.productRepository = productRepository;
    this.orderActionLogRepository = orderActionLogRepository;
    this.orderRepository = orderRepository;
    this.orderItemRepository = orderItemRepository;
    this.trackingService = trackingService1;
    this.viettelPostMockClient = viettelPostMockClient;
  }

  @Override
  public void prepareOrder(OrderPrepareRequest request, Integer userId) {
    if (request == null
        || request.getOrderIds() == null
        || request.getOrderIds().isEmpty()
        || request.getWarehouseCode() == null
        || request.getWarehouseName() == null) {
      throw new BusinessException(MessageCode.INVALID_ORDER);
    }

    List<OrderResponse> orders = orderRepository.getOrderByIds(request.getOrderIds());
    //    if (orders.isEmpty()) {
    //      throw new BusinessException(MessageCode.ORDER_NOT_FOUND);
    //    }
    //
    //    for (OrderResponse order : orders) {
    //      //      if (order.getOrderStatus() != OrderStatus.WAIT_PREPARE) {
    //      //        throw new BusinessException(MessageCode.ORDER_NOT_IN_WAIT_PREPARE_STATUS);
    //      //      }
    //      order.setSubStatus(OrderSubStatus.PREPARING);
    //      int updated =
    //              orderRepository.uploadstatus(
    //                      request.getOrderIds(), OrderStatus.WAIT_SHIPPING,
    // OrderSubStatus.PREPARING);
    //    }
    int updated =
        orderRepository.uploadstatus(
            request.getOrderIds(), OrderStatus.WAIT_SHIPPING, OrderSubStatus.PREPARING);
    //        if (updated != orders.size()) {
    //          throw new BusinessException(MessageCode.ORDER_UPDATE_FAILED);
    //        }

    // Gọi API tạo vận đơn Viettel Post Mock
    for (OrderResponse order : orders) {

      MockCreateShipmentRequest shipmentRequest =
          new MockCreateShipmentRequest(
              String.valueOf(order.getId()),
              order.getReceiverName(),
              order.getReceiverPhone(),
              order.getFullAddress(),
              order.getTotalPayment(),
              order.getTotalWeight());

      MockShipmentResponse response = viettelPostMockClient.createShipment(shipmentRequest);
      // Lưu mã vận đơn trả về từ Viettel Post Mock
      String trackingNumber = response.orderNumber();
      int shipmentUpdated =
          orderRepository.updateOrdersTrackingNumber(trackingNumber, order.getId());
      // order.setShippingProvider("VIETTELPOST");
    }
  }

  @Override
  public void uploadOrderStatus(
      List<Integer> orderId, OrderStatus orderStatus, OrderSubStatus orderSubStatus) {
    orderRepository.uploadstatus(orderId, orderStatus, orderSubStatus);
  }

  @Override
  public BaseResponse<PagingResponse<List<OrderResponse>>> listOrder(PageRequest pagerequest) {

    int totalCount = 10;
    long totalpage = 2;
    // TODO: Bổ sung các thông tin và danh sách đơn hàng
    // 1. Lấy danh sách đơn hàng
    List<OrderResponse> order = orderRepository.listorder(pagerequest);
    System.out.println("order" + order);
    // 2. Kiểm tra đơn hàng rỗng

    // 3. Lấy danh sách derid của đơn hàng duùng cho bớc sau
    // Thay vì truy vấn từng đơn hàng một, ta lấy danh sách ID rồi truy vấn nhiều đơn hàng cùng lúc
    // Tránh N+1 query
    List<Integer> orderIds = order.stream().map(OrderResponse::getId).toList();
    System.out.println("derIds" + orderIds);
    // 4. Lấy danh sách sản phẩm trong đơn hàng
    List<OrderItemDto> item = orderItemRepository.findorderitem(orderIds);
    System.out.println("orderitem" + item);
    // 5. Nhóm sp theo từng ơn hàng
    Map<Integer, List<OrderItemDto>> itemMap = groupOrderItemsByOrderId(item);

    System.out.println("itemMap" + itemMap);

    // 6. Gán sản phẩm vào từng đơn hàng
    order.forEach(o -> {
      o.setOrderitems(itemMap.getOrDefault(o.getId(), new ArrayList<>()));
    });

    // page info
    PageInfo pageInfo = new PageInfo();
    pageInfo.setPageNo(pagerequest.getPageNo());
    pageInfo.setPageSize(pagerequest.getPageSize());
    pageInfo.setTotalCount(totalCount);
    pageInfo.setTotalPage(totalpage);
    // paging response
    PagingResponse<List<OrderResponse>> pagingResponse = new PagingResponse<>();
    pagingResponse.setPageInfo(pageInfo);
    pagingResponse.setData(order);
    // base response
    BaseResponse<PagingResponse<List<OrderResponse>>> response = new BaseResponse<>();
    response.setMessage("Successful!");
    response.setData(pagingResponse);
    return response;
  }

  // Map sp vào đơn hàng

  private Map<Integer, List<OrderItemDto>> groupOrderItemsByOrderId(List<OrderItemDto> items) {

    if (items == null || items.isEmpty()) {
      return new HashMap<>();
    }

    return items.stream().collect(Collectors.groupingBy(OrderItemDto::getOrderId));
  }

  @Override
  public CheckoutPreviewResponse checkoutPreview(CheckoutPreviewRequest request) {
    validateRequest(request);
    // 1. Lấy danh sách campainId duy nhất lấy campaign ID từ các item trong request và loại bỏ ID
    // trùng nhau.
    Set<Integer> uniqueCampaignIds = getuniqueCampaignIdsInCheckoutPreviewRequest(request);
    System.out.println("A" + uniqueCampaignIds);
    // Lấy thông tin campain
    List<CampainResponse> campainInfo = campaignPort.getCampaignInfoById(uniqueCampaignIds);
    System.out.println("B" + campainInfo);
    // 3. Lấy thông tin campain product
    List<CampaignProductResponse> campaignProductInfos =
        campaignPort.findCampaignProductByCampaignIdIn(uniqueCampaignIds);
    System.out.println("campaignProductInfos" + campaignProductInfos);
    // 4. Kiểm tra campain và stock: Sản phẩm trong campain có hợp lệ về thời gian không
    checkCampaignExpired(campainInfo, campaignProductInfos, request);
    // 5. Kiểm tra số lượng hàng tồn kho có đủ đáp ứng số lượng người dùng muốn mua không
    checkinventorystock(request, campaignProductInfos);
    List<ItemSelection> selections =
        request.getItem().stream()
            .map(item ->
                new ItemSelection(
                    item.getProduct_id(),
                    item.getSku_id(),
                    item.getCampaign_id(),
                    item.getQuantity()))
            .collect(Collectors.toList());
    // 7. Lấy thông tin SKU
    List<SkuResponse> skuInfos = loadSkuInfosForSelections(selections);
    // 8. Map Campaign Product
    Map<SkuCampaignKey, CampainProduct> campaignProductMap = loadCampaignProductMap(selections);
    // 9. Build SKU Preview
    List<SkuPreviewDto> skus = buildSkuResponses(selections, skuInfos, campaignProductMap);

    // 10. Build response

    return buildCheckoutReponse(skus);
  }

  public Set<Integer> getUniqueCampaignIds(List<OrderRequest> orderRequests) {
    return orderRequests.stream().map(OrderRequest::getCampaignId).collect(Collectors.toSet());
  }

  private Set<Integer> getUniqueSkuIds(List<OrderRequest> orders) {

    return orders.stream()
        .flatMap(order -> order.getItem().stream())
        .map(item -> item.getSkuId())
        .collect(Collectors.toSet());
  }

  private Map<Integer, SkuResponse> buildSkuResMap(
      Set<Integer> uniqueSkuIds, Set<Integer> uniqueCampaignIds) {
    List<SkuResponse> skuResList =
        productSkuRepository.findSkuWithCampaignStock(uniqueSkuIds, uniqueCampaignIds);
    return skuResList.stream().collect(Collectors.toMap(SkuResponse::getId, Function.identity()));
  }

  // Xử lý validate tạo đơn hàng
  private void validateCreateOrder(
      List<OrderRequest> orderRequests,
      Map<Integer, CampaignProductResponse> skuCampaignInfoMap,
      Map<Integer, SkuResponse> skuResMap,
      CreateOrderRequest createorderRequest) {
    BigDecimal calculatedTotal =
        calculateTotalOrderAmount(orderRequests, skuCampaignInfoMap, skuResMap);
    checkTotalAmount(createorderRequest.getTotalAmount(), calculatedTotal);
  }

  private Map<Integer, CampaignProductResponse> buildSkuInCampaignMap(
      List<CampaignProductResponse> campaignProductInfos) {
    return campaignProductInfos.stream()
        .collect(Collectors.toMap(CampaignProductResponse::getSkuId, Function.identity()));
  }

  private Map<Integer, CampainResponse> buildCampaignMap(List<CampainResponse> campaignInfos) {
    return campaignInfos.stream()
        .collect(Collectors.toMap(CampainResponse::getId, Function.identity()));
  }

  private List<OrderItem> buildOrderItems(
      OrderRequest orderReq,
      Map<Integer, CampaignProductResponse> skuInfoMap,
      Map<Integer, SkuResponse> skuResMap) {
    List<OrderItem> items = new ArrayList<>();
    for (OrderItemRequest itemReq : orderReq.getItem()) {
      CampaignProductResponse skuInfo = skuInfoMap.get(itemReq.getSkuId());
      SkuResponse skuRes = skuResMap.get(itemReq.getSkuId());
      BigDecimal originalPrice = skuInfo.getPrice(); // gia goc
      BigDecimal unitPrice = skuInfo.getDisCountPrice(); // gia ban
      BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
      Integer totalWeight = itemReq.getQuantity() * skuRes.getWeightGram();

      OrderItem orderItem = new OrderItem();
      orderItem.setSkuId(itemReq.getSkuId());
      orderItem.setQuantity(itemReq.getQuantity());
      orderItem.setOriginalPrice(originalPrice);
      orderItem.setUnitPrice(unitPrice);
      orderItem.setTotalPrice(totalPrice);
      orderItem.setTotalWeight(totalWeight);

      items.add(orderItem);
    }

    return items;
  }

  private void buildOrders(
      List<OrderRequest> orderRequests,
      Map<Integer, CampaignProductResponse> skuCampaignInfoMap,
      List<Order> orders,
      Map<Integer, List<OrderItem>> orderItemMap,
      Map<Integer, CampainResponse> campaignInfoMap,
      Map<Integer, SkuResponse> skuResMap,
      Integer userId) {
    for (int i = 0; i < orderRequests.size(); i++) {
      OrderRequest orderReq = orderRequests.get(i);
      Order order = new Order();
      order.setOrderStatus(OrderStatus.WAIT_PAYMENT);
      order.setProductId(orderReq.getProductId());
      order.setCampaignId(orderReq.getCampaignId());
      order.setCreatedBy(userId.toString());
      order.setShipperCode(orderReq.getShipping_service_code());
      order.setShipperName(orderReq.getShipping_service_name());
      order.setCreatedAt(LocalDateTime.now());
      List<OrderItem> items = buildOrderItems(orderReq, skuCampaignInfoMap, skuResMap);

      Integer itemQuantity = items.stream().map(OrderItem::getQuantity).reduce(0, Integer::sum);
      BigDecimal itemTotal =
          items.stream().map(OrderItem::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
      Integer totalWeight = items.stream().map(OrderItem::getTotalWeight).reduce(0, Integer::sum);
      String shippingServiceCode = orderReq.getShipping_service_code();
      BigDecimal shippingFee = shippingRepository.getShippingFeeByServiceCode(shippingServiceCode);
      order.setTotalPrice(
          itemTotal.add(shippingFee)); // tong tien don hang = tong tien san pham + phi van chuyen
      order.setTotalWeight(totalWeight);
      order.setTotalQuantity(itemQuantity);
      order.setTotalPayment(
          itemTotal.add(shippingFee)); // tong tien thanh toan = tong tien san pham + phi van chuyen
      order.setShippingFee(shippingFee); // phi van chuyen: shippingFee
      orders.add(order);
      orderItemMap.put(i, items);
    }
  }

  @Override
  public OrderCreateResponse createOrder(CreateOrderRequest createorderRequest, Integer userId) {
    // Check valadate request
    if (createorderRequest == null
        || createorderRequest.getOrders() == null
        || createorderRequest.getOrders().isEmpty()) {
      throw new BusinessException(MessageCode.INVALID_ORDER);
    }
    List<OrderRequest> orderRequests = createorderRequest.getOrders();
    // ---------------------------------------------------------//
    // Lấy thông tin campain từ request
    Set<Integer> uniqueCampaignIds = getUniqueCampaignIds(orderRequests);
    // Lấy thông tin SKU từ request
    Set<Integer> uniqueSkuIds = getUniqueSkuIds(orderRequests);
    // Lấy thông tin Campaign
    List<CampainResponse> campaignInfos = campaignPort.getCampaignInfoById(uniqueCampaignIds);
    // Lấy sản phẩm thuộc Campaign
    List<CampaignProductResponse> campaignProductInfos =
        campaignPort.findCampaignProductByCampaignIdIn(uniqueCampaignIds);
    // Build map SKU
    Map<Integer, SkuResponse> skuResMap = buildSkuResMap(uniqueSkuIds, uniqueCampaignIds);
    // Check validate
    validateCreateOrder(
        orderRequests, buildSkuInCampaignMap(campaignProductInfos), skuResMap, createorderRequest);
    // chuyển List thành Map để tra cứu nhanh hơn.
    Map<Integer, CampaignProductResponse> skuCampaignInfoMap =
        buildSkuInCampaignMap(campaignProductInfos);
    Map<Integer, CampainResponse> campaignInfoMap = buildCampaignMap(campaignInfos);
    List<Order> orders = new ArrayList<>();
    Map<Integer, List<OrderItem>> orderItemMap = new HashMap<>();
    buildOrders(
        orderRequests,
        skuCampaignInfoMap,
        orders,
        orderItemMap,
        campaignInfoMap,
        skuResMap,
        userId);
    System.out.println("Orders" + orders);
    System.out.println("Orders1" + skuCampaignInfoMap);
    System.out.println("Orders2" + orderItemMap);
    System.out.println("Orders3" + orderRequests);
    System.out.println("Orders4" + skuResMap);

    //    int savedOrders = orderRepository.saveAll(orders);
    //
    //    List<Integer> orderIds = orders.stream().map(Order::getOrderId).toList();
    //    List<OrderItem> orderItems = buildOrderItem(orders, orderItemMap);
    //    // Cập nhật kho campain khi mua sản phẩm
    //    decreaseStock(orderRequests, orderItems, campaignProductInfos);
    //    orderItemRepository.saveAll(orderItems);
    //    // Ghi vào bảng order_action log
    //    writeLogOrder(orders);
    //    // Ghi vào hành trình đơn hàng với đơn chờ thanh toán
    //    trackingService.createtracking(orderIds, OrderTrackingStatus.S001);
    //    // Tính tổng tiền đơn hàng
    //    BigDecimal totalPayment =
    //        orders.stream()
    //            .map(Order::getTotalPrice)
    //            .filter(Objects::nonNull)
    //            .reduce(BigDecimal.ZERO, BigDecimal::add);
    OrderCreateResponse response = new OrderCreateResponse();
    //    response.setOrderId(orderIds);
    //    response.setTotal_payment(totalPayment);
    //    response.setPayment_method(PaymentMethod.QR);
    return response;
  }

  // Hàm lấy thông tin order từ request payment gửi lên
  @Override
  public List<OrderResponse> getOrderByIds(List<Integer> orderIds) {
    return orderRepository.getOrderByIds(orderIds);
  }

  // Lấy order theo campaignID
  public List<Order> getOrrderByCampaignId(Integer campaignId) {
    return orderRepository.getOrrderByCampaignId(campaignId);
  }

  @Override
  @Transactional
  public void cancelorder(OrderCancelRequest request, Integer userId, CancelSource cancelSource) {
    System.out.println("cancelSource1: " + cancelSource);
    if (request == null || request.getOrderId() == null || cancelSource == null || userId == null) {
      throw new BusinessException(MessageCode.INVALID_ORDER);
    }
    Order order = orderRepository.getOrderById(request.getOrderId());
    if (order == null) {
      throw new BusinessException(MessageCode.ORDER_NOT_FOUND);
    }
    if (order.getOrderStatus() == OrderStatus.CANCELLED) {
      throw new BusinessException(MessageCode.ORDER_ALREADY_CANCELLED);
    }
    // UPDATE có điều kiện là chốt chống race-condition; chỉ một request có thể hủy đơn.
    int updated = uploadOrderCancel(order, request, userId, cancelSource);
    if (updated == 0) {
      throw new BusinessException(MessageCode.ORDER_ALREADY_CANCELLED);
    }
    // Chỉ hoàn kho sau khi cập nhật trạng thái hủy thành công.
    restoreCampaignProductStock(order);
    restoreCampaignStock(order);
    writeCancelHistory(order, cancelSource);
    createOrderTracking(order, cancelSource);
  }

  // Hàm cộng lại stock campain
  public void restoreCampaignStock(Order order) {
    List<OrderItem> orderItems = orderItemRepository.findorderitem1(order.getOrderId());
    Map<Integer, Integer> campaignRestore =
        orderItems.stream()
            .collect(
                Collectors.groupingBy(
                    OrderItem::getCampaignId, Collectors.summingInt(OrderItem::getQuantity)));

    campaignRestore.forEach(
        (campaignId, quantity) -> campainRepository.restoreQuantity(campaignId, quantity));
  }

  // Hàm cộng lại cho stock campain
  public void restoreCampaignProductStock(Order order) {
    // Hoàn đúng SKU trong đúng campaign; cùng một SKU có thể xuất hiện ở nhiều campaign.
    List<OrderItem> orderItems = orderItemRepository.findorderitem1(order.getOrderId());
    Map<String, Integer> restoreMap =
        orderItems.stream()
            .collect(
                Collectors.groupingBy(
                    item -> item.getCampaignId() + ":" + item.getSkuId(),
                    Collectors.summingInt(OrderItem::getQuantity)));
    restoreMap.forEach((key, quantity) -> {
      String[] ids = key.split(":");
      campainProductRepository.restoreStock(
          Integer.valueOf(ids[0]), Integer.valueOf(ids[1]), quantity);
    });
  }

  // Ghi log theo nguon huy
  private CancelHistoryConfig getCancelHistoryConfig(CancelSource source, String reason) {
    return switch (source) {
      case BUYER ->
          new CancelHistoryConfig(
              RoleAction.BUYER,
              TypePersonCancel.BUYER,
              OrderTrackingStatus.S007,
              "Đơn hàng bị huỷ vì " + reason,
              "Đơn hàng bị huỷ vì " + reason);

      case SELLER ->
          new CancelHistoryConfig(
              RoleAction.SELLER,
              TypePersonCancel.SELLER,
              OrderTrackingStatus.S006,
              "Seller hủy đơn vì lý do " + reason,
              "Seller hủy đơn vì lý do " + reason);

      case ADMIN ->
          new CancelHistoryConfig(
              RoleAction.ADMIN,
              TypePersonCancel.ADMIN_CMS,
              OrderTrackingStatus.S009,
              "Admin hủy đơn vì lý do " + reason,
              "Admin hủy đơn vì lý do " + reason);

      case CAMPAIGN ->
          new CancelHistoryConfig(
              RoleAction.SYSTEM,
              TypePersonCancel.SELLER,
              OrderTrackingStatus.S010,
              "Seller hủy đơn do kết thúc chiến dịch",
              "Seller hủy đơn do kết thúc chiến dịch");

      case SYSTEM ->
          new CancelHistoryConfig(
              RoleAction.SYSTEM,
              TypePersonCancel.SYSTEM,
              OrderTrackingStatus.S003,
              "Đơn hàng bị hủy bởi hệ thống",
              "Đơn hàng bị hủy tự động bởi hệ thống");
    };
  }

  @Override
  @Transactional
  public void cancelOrders(
      List<OrderCancelRequest> items, CancelSource cancelSource, Integer userId) {
    System.out.println("cancelSource2: " + cancelSource);
    if (items == null || items.isEmpty()) {
      return;
    }
    for (OrderCancelRequest item : items) {
      // Dùng chung một luồng kiểm tra và hủy đơn cho API đơn lẻ và hủy theo Campaign.
      cancelorder(item, userId, cancelSource);
    }
  }

  @Override
  public Map<OrderStatus, Integer> countOrdersByStatus() {

    // 1. Lấy số lượng đơn hàng theo trạng thái từ database
    List<OrderStatusCountDto> results = orderRepository.countOrdersByStatus();

    // 2. Khởi tạo tất cả trạng thái với số lượng bằng 0
    Map<OrderStatus, Integer> statusCounts = new LinkedHashMap<>();

    for (OrderStatus status : OrderStatus.values()) {
      statusCounts.put(status, 0);
    }

    // 3. Map kết quả database vào enum OrderStatus
    for (OrderStatusCountDto item : results) {
      try {
        OrderStatus status = item.getStatusCode();
        statusCounts.put(status, item.getTotal());
      } catch (IllegalArgumentException e) {
        System.out.println("Unknown status: " + item.getStatusCode());
      }
    }

    return statusCounts;
  }

  private void createOrderTracking(Order order, CancelSource source) {
    System.out.println("source: " + source);
    CancelHistoryConfig config = getCancelHistoryConfig(source, order.getNotecancel());
    System.out.println("config: " + config);
    OrderTracking orderTracking = new OrderTracking();
    orderTracking.setOrderId(order.getOrderId());
    orderTracking.setOrderTrackingStatus(config.trackingStatus());
    orderTracking.setBuyerMsg(config.description);
    orderTrackingRepository.saveAll(List.of(orderTracking));
  }

  private void writeCancelHistory(Order order, CancelSource source) {

    CancelHistoryConfig config = getCancelHistoryConfig(source, order.getNotecancel());
    Actionlog orderActionLog = new Actionlog();
    orderActionLog.setOrderId(order.getOrderId());
    orderActionLog.setAction(config.action());
    orderActionLog.setRoleAction(config.roleAction());
    orderActionLog.setDescription(config.description());
    orderActionLogRepository.saveorder(orderActionLog);
  }

  // Hàm chi tiết sản phẩm
  @Override
  public OrderDetailResponse orderdetail(Integer orderId) {
    Order order = orderRepository.getOrderById(orderId);
    OrderDetailResponse orderDetailResponse = new OrderDetailResponse();
    orderDetailResponse.setOrderId(orderId);
    orderDetailResponse.setOrderStatus(order.getOrderStatus());
    orderDetailResponse.setOrderSubStatus(order.getSubOrderStatus());
    orderDetailResponse.setTotalAmout(order.getTotalPrice());
    orderDetailResponse.setTrackingNumber(order.getTrackingNumber());
    List<OrderItem> orderItems = orderItemRepository.findorderitem1(orderId);
    orderDetailResponse.setOrderitems(
        orderItems.stream()
            .map(item -> {
              OrderItem orderItem = new OrderItem();
              orderItem.setQuantity(item.getQuantity());
              orderItem.setSkuId(item.getSkuId());
              orderItem.setTotalPrice(item.getTotalPrice());
              orderItem.setProductName(item.getProductName());
              orderItem.setSkuImage(item.getSkuImage());
              orderItem.setOrderId(item.getOrderId());
              orderItem.setOriginalPrice(item.getOriginalPrice());
              orderItem.setUnitPrice(item.getUnitPrice());

              return orderItem;
            })
            .toList());

    return orderDetailResponse;
  }

  private int uploadOrderCancel(
      Order order, OrderCancelRequest request, Integer userId, CancelSource cancelSource) {
    order.setNotecancel(request.getNotecancel());
    order.setOrderStatus(OrderStatus.CANCELLED);
    order.setCancelAt(LocalDateTime.now());
    // order.setOrder_status(paid ? OrderStatus.REFUND_PENDING : OrderStatus.CANCELLED);
    order.setTypeCancel(cancelSource);
    order.setCancelledBy(userId.toString());
    return orderRepository.uploadOrderCancel(order);
  }

  // Hàm ghi vào lịch sử tác động đơn hàng khi đơn ch thanh toán
  private void writeLogOrder(List<Order> orders) {
    RoleAction role = RoleAction.BUYER;
    String action = "Đơn hàng đã được đặt";
    String description = "Đơn hàng đã được đặt";
    for (Order order : orders) {
      Actionlog orderActionLog = new Actionlog();
      orderActionLog.setOrderId(order.getOrderId());
      orderActionLog.setAction(action);
      orderActionLog.setRoleAction(role);
      orderActionLog.setDescription(description);
      orderActionLogRepository.saveorder(orderActionLog);
    }
  }

  private OrderTracking buildInitialTracking(Integer id, OrderTrackingStatus orderTrackingStatus) {
    OrderTracking orderTracking = new OrderTracking();
    orderTracking.setOrderId(id);
    orderTracking.setOrderTrackingStatus(orderTrackingStatus);
    orderTracking.setBuyerMsg(orderTrackingStatus.getBuyerMsg());
    return orderTracking;
  }

  // Trừ kho campain & campainproduct khi mua sản phẩm
  private void decreaseStock(
      List<OrderRequest> orderRequests,
      List<OrderItem> orderItems,
      List<CampaignProductResponse> campaignProductInfos) {

    Map<Integer, Integer> skuToCampaignProduct =
        campaignProductInfos.stream()
            .collect(
                Collectors.toMap(
                    CampaignProductResponse::getSkuId, CampaignProductResponse::getId));

    List<Integer> failedCampaignProducts = new ArrayList<>();
    for (OrderItem item : orderItems) {
      Integer campaignProductId = skuToCampaignProduct.get(item.getSkuId());
      int updated = campaignPort.decreaseStock(campaignProductId, item.getQuantity());
      if (updated == 0) {
        failedCampaignProducts.add(campaignProductId);
      }
    }
    if (!failedCampaignProducts.isEmpty()) {
      throw new BusinessException(MessageCode.INSUFFICIENT_STOCK, failedCampaignProducts);
    }
    // Trừ stock bảng campain khi mua hàng (đã fix)
    Map<Integer, Integer> campaignTotalQty =
        orderRequests.stream()
            .collect(
                Collectors.groupingBy(
                    OrderRequest::getCampaignId,
                    Collectors.summingInt(order ->
                        order.getItem().stream().mapToInt(OrderItemRequest::getQuantity).sum())));
    campaignTotalQty.forEach((campaignId, totalQuantity) -> {
      try {
        campaignPort.decreaseTotalStock(campaignId, totalQuantity);
      } catch (Exception e) {
        throw new BusinessException(MessageCode.INSUFFICIENT_STOCK);
      }
    });
  }

  private List<OrderItem> buildOrderItem(
      List<Order> orders, Map<Integer, List<OrderItem>> orderItemMap) {

    List<OrderItem> orderItems = new ArrayList<>();

    for (int i = 0; i < orders.size(); i++) {

      Integer orderId = orders.get(i).getOrderId();
      List<OrderItem> items = orderItemMap.get(i);

      for (OrderItem item : items) {
        item.setOrderId(orderId);
        orderItems.add(item);
      }
    }

    return orderItems;
  }

  private BigDecimal calculateTotalOrderAmount(
      List<OrderRequest> requests,
      Map<Integer, CampaignProductResponse> skuCampaignInfoMap,
      Map<Integer, SkuResponse> skuResMap) {

    BigDecimal total = BigDecimal.ZERO;

    for (OrderRequest request : requests) {

      List<OrderItem> items = buildOrderItems(request, skuCampaignInfoMap, skuResMap);

      BigDecimal itemTotal =
          items.stream().map(OrderItem::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);

      BigDecimal shippingFee =
          shippingRepository.getShippingFeeByServiceCode(request.getShipping_service_code());

      total = total.add(itemTotal.add(shippingFee));
    }

    return total;
  }

  private void checkTotalAmount(BigDecimal requestTotalAmount, BigDecimal calculatedTotal) {

    if (requestTotalAmount == null || requestTotalAmount.compareTo(calculatedTotal) != 0) {

      throw new BusinessException(MessageCode.TOTAL_AMOUNT_MISMATCH);
    }
  }

  // Tính tiền tổng đơn hàng
  private BigDecimal calculateTotalPrice(List<SkuPreviewDto> skus) {

    return skus.stream()
        .map(item ->
            item.getPrice() != null
                ? item.getPriceDiscount().multiply(BigDecimal.valueOf(item.getQuantity()))
                : BigDecimal.ZERO)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  private CheckoutPreviewResponse buildCheckoutReponse(List<SkuPreviewDto> skus) {

    CheckoutPreviewResponse response = new CheckoutPreviewResponse();
    response.setPaymentMethod(PaymentMethod.QR);
    response.setSkus(skus);
    response.setTotalPrice(calculateTotalPrice(skus));
    return response;
  }

  private List<SkuPreviewDto> buildSkuResponses(
      List<ItemSelection> selections,
      List<SkuResponse> skuInfos,
      Map<SkuCampaignKey, CampainProduct> campaignProductMap) {

    // Tạo Map SKU để tìm kiếm nhanh
    Map<Integer, SkuResponse> skuMap =
        skuInfos.stream()
            .collect(
                Collectors.toMap(
                    SkuResponse::getId, Function.identity(), (existing, replacement) -> existing));

    return selections.stream()
        .map(selection -> {
          // Lấy thông tin SKU
          SkuResponse sku = skuMap.get(selection.skuId());
          if (sku == null) {
            throw new RuntimeException("SKU not found: " + selection.skuId());
          }
          // Lấy thông tin Campaign Product
          SkuCampaignKey key = new SkuCampaignKey(selection.skuId(), selection.campaignId());

          CampainProduct campaignProduct = campaignProductMap.get(key);

          // Build response
          SkuPreviewDto response = new SkuPreviewDto();

          response.setSkuId(sku.getId());
          response.setCampaign_id(sku.getCampaignId());
          response.setProduct_id(sku.getProductId());
          response.setProduct_name(sku.getProductName());
          response.setQuantity(selection.quantity());
          response.setSkuImageUrl(sku.getImageUrl());
          response.setTypeProduct(sku.getTypeProduct());
          response.setAttribute(sku.getAttribute());

          // Giá bán
          if (campaignProduct != null) {
            response.setPrice(campaignProduct.getPrice());
            response.setStockCampaign(campaignProduct.getStockCampaign());
            response.setPriceDiscount(campaignProduct.getPriceDiscount());

          } else {
            response.setPrice(sku.getPrice());
          }
          return response;
        })
        .collect(Collectors.toList());
  }

  private List<SkuResponse> loadSkuInfosForSelections(List<ItemSelection> selections) {
    Set<Integer> skuIds =
        selections.stream()
            .map(ItemSelection::skuId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
    Set<Integer> campaignIds =
        selections.stream()
            .map(ItemSelection::campaignId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
    return productSkuRepository.findSkuWithCampaignStock(skuIds, campaignIds);
  }

  private Map<SkuCampaignKey, CampainProduct> loadCampaignProductMap(
      List<ItemSelection> selections) {

    List<Integer> campaignIds =
        selections.stream().map(ItemSelection::campaignId).distinct().toList();

    Set<SkuCampaignKey> requestKeys =
        selections.stream()
            .map(s -> new SkuCampaignKey(s.skuId(), s.campaignId()))
            .collect(Collectors.toSet());

    return campainProductRepository.findAllByCampaignIds(campaignIds).stream()
        .filter(cp -> requestKeys.contains(new SkuCampaignKey(cp.getSkuId(), cp.getCampaignId())))
        .collect(
            Collectors.toMap(
                cp -> new SkuCampaignKey(cp.getSkuId(), cp.getCampaignId()), Function.identity()));
  }

  // Kiểm tra số lượng hàng tồn kho có đủ đáp ứng số lượng người dùng muốn mua không
  public void checkinventorystock(
      CheckoutPreviewRequest request, List<CampaignProductResponse> campainProductInfo) {
    // 1. Lấy số lượng sp đặt mua
    Map<Integer, Integer> quantitySkuMap;
    quantitySkuMap = getQuantitySkuMapFromRequest(request);
    //    if (request == null) {
    //           quantitySkuMap = getQuantitySkuMapFromOrders(orders);
    //    } else {
    //      quantitySkuMap = getQuantitySkuMapFromRequest(request);
    //    }
    // 2. Lấy số lượng tồn kho của từng SKU
    Map<Integer, Integer> stockSkuMap = getStockSkuMap(campainProductInfo);
    // 3. Kiểm tra SKu hết hàng
    List<Integer> outOfStockSku =
        quantitySkuMap.keySet().stream()
            .filter(skuId -> stockSkuMap.getOrDefault(skuId, 0) == 0)
            .toList();
    // 4. Xử lý trường hợp SKU hết hàng
    if (!outOfStockSku.isEmpty() && request == null)
      throw new BusinessException(
          MessageCode.SKU_OUT_OF_STOCK, outOfStockSku.stream().map(String::valueOf).toList());

    if (!outOfStockSku.isEmpty()) {
      List<ProductSkuDTO> outOfStockSkus =
          productSkuRepository.findSkuByIds(outOfStockSku).stream()
              .map(this::toProductSkuDTO)
              .toList();
      throw new BusinessException(MessageCode.SKU_OUT_OF_STOCK, outOfStockSkus);
    }
    // 5. Kiểm tra số lượng đặt mua vượt quá tồn kho
    Map<Integer, Integer> exceedStockSku = getExceedStockSku(quantitySkuMap, stockSkuMap);
    // 6. Xử lý lỗi vượt quá tồn kho khi request = null
    if (!exceedStockSku.isEmpty() && request == null)
      throw new BusinessException(MessageCode.INSUFFICIENT_STOCK, exceedStockSku);
    // 7. Xử lý lỗi vượt quá tồn kho khi request !=null
    if (!exceedStockSku.isEmpty()) {
      List<Product_Sku> skuList =
          productSkuRepository.findSkuByIds(new ArrayList<>(exceedStockSku.keySet()));
      List<ExceedStockSkuDTO> exceedStockSkuDTO =
          skuList.stream()
              .map(sku ->
                  new ExceedStockSkuDTO(toProductSkuDTO(sku), exceedStockSku.get(sku.getId())))
              .toList();
      throw new BusinessException(MessageCode.INSUFFICIENT_STOCK, exceedStockSkuDTO);
    }
  }

  private Map<Integer, Integer> getExceedStockSku(
      Map<Integer, Integer> quantitySkuMap, Map<Integer, Integer> stockSkuMap) {
    return quantitySkuMap.entrySet().stream()
        .filter(e -> e.getValue() > stockSkuMap.getOrDefault(e.getKey(), 0))
        .collect(Collectors.toMap(Map.Entry::getKey, e -> stockSkuMap.getOrDefault(e.getKey(), 0)));
  }

  private ProductSkuDTO toProductSkuDTO(Product_Sku sku) {
    ProductSkuDTO productSkuDTO = new ProductSkuDTO();
    productSkuDTO.setSkuCode(sku.getSku_code());
    productSkuDTO.setAttribute(sku.getAttribute());
    productSkuDTO.setPrice(sku.getPrice());
    productSkuDTO.setStock(sku.getStock());
    productSkuDTO.setStatus(sku.getStatus());
    productSkuDTO.setTypeProduct(sku.getType_product());
    productSkuDTO.setWeightGram(sku.getWeight_gram());
    productSkuDTO.setHeightCm(sku.getHeight_cm());
    productSkuDTO.setLengthCm(sku.getLength_cm());
    return productSkuDTO;
  }

  // Lấy số lượng đặt mua
  public Map<Integer, Integer> getQuantitySkuMapFromRequest(CheckoutPreviewRequest request) {
    return request.getItem().stream()
        .collect(
            Collectors.toMap(
                CheckoutPreviewItem::getSku_id, CheckoutPreviewItem::getQuantity, Integer::sum));
  }

  // Lấy sl tồn kho của ừng SKU
  public Map<Integer, Integer> getStockSkuMap(List<CampaignProductResponse> campainProductInfo) {
    return campainProductInfo.stream()
        .collect(
            Collectors.toMap(
                CampaignProductResponse::getSkuId, CampaignProductResponse::getStockCampaign));
  }

  public void checkCampaignExpired(
      List<CampainResponse> campainInfo,
      List<CampaignProductResponse> campaignProductInfos,
      CheckoutPreviewRequest request) {
    // Check time campain
    List<CampainResponse> expiredcampaign =
        campainInfo.stream()
            .filter(campaign -> campaignPort.isCampaignExpried(campaign.getEndTime()))
            .toList();
    if (!expiredcampaign.isEmpty()) {
      Set<Integer> expiredCampaignIds =
          expiredcampaign.stream().map(CampainResponse::getId).collect(Collectors.toSet());

      List<Integer> expriredSkuIds =
          campaignProductInfos.stream()
              .filter(productInfo -> expiredCampaignIds.contains(productInfo.getCampaignId()))
              .map(CampaignProductResponse::getSkuId)
              .distinct()
              .toList();

      if (!expiredCampaignIds.isEmpty() && request == null) {
        throw new BusinessException(MessageCode.CAMPAIGN_INACTIVE);
      }
    }
  }

  public Set<Integer> getuniqueCampaignIdsInCheckoutPreviewRequest(CheckoutPreviewRequest request) {
    return request.getItem().stream()
        .map(CheckoutPreviewItem::getCampaign_id)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());
  }

  public void validateRequest(CheckoutPreviewRequest request) {
    // 1. request null hoặc rỗng -> tạo 1 hàm trả về gi trị rỗng
  }

  public List<ShippingServicesResponse> getAvailableServices() {
    return shippingRepository.getAvailableServices();
  }

  @Override
  @Transactional
  public void received(Integer orderId) {
    uploadOrderStatus(List.of(orderId), OrderStatus.DELIVERED, null);
    updateCustomerReceivedAt(orderId);
    Order order = orderRepository.getOrderById(orderId);
    System.out.println("ABCD" + order);
    // Kiểm tra dữ liệu bảng productstart
    Order orderbyproductStats = orderRepository.getproductStats(order.getProductId());
    if (orderbyproductStats == null) {
      insertProductStats(order.getTotalQuantity(), order.getProductId());
    } else {
      updatetotalProductById(order.getProductId(), order.getTotalQuantity());
    }
    actionLogService.writelog(orderId, OrderTrackingStatus.S501);
  }

  public void insertProductStats(Integer totalQuantity, Integer productId) {
    orderRepository.inserttotalProductById(totalQuantity, productId);
  }

  @Override
  public void getupdateExpectedDelivery(
      List<Integer> orderIds, LocalDateTime expectedDeliveryTime) {
    orderRepository.updateExpectedDelivery(orderIds, expectedDeliveryTime);
  }

  public void updatetotalProductById(Integer productId, Integer quantity) {
    orderRepository.updatetotalProductById(productId, quantity);
  }

  public void updateCustomerReceivedAt(Integer orderId) {

    orderRepository.updateCustomerReceivedAt(orderId);
  }

  public record CancelHistoryConfig(
      RoleAction roleAction,
      TypePersonCancel typePersonCancel,
      OrderTrackingStatus trackingStatus,
      String action,
      String description) {}

  private record SkuCampaignKey(Integer skuId, Integer campaignId) {}

  // TODO Check lại thiếu cartID
  private record ItemSelection(
      Integer productId, Integer skuId, Integer campaignId, Integer quantity) {}
}
