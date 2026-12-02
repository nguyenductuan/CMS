package com.vt.cms.order.application.service.impl;

import com.vt.cms.Exception.BusinessException;
import com.vt.cms.base.enums.MessageCode;
import com.vt.cms.base.enums.RoleAction;
import com.vt.cms.base.request.Pagerequest;
import com.vt.cms.base.response.BaseResponse;
import com.vt.cms.campain.application.dto.response.CampaignProductResponse;
import com.vt.cms.campain.application.dto.response.CampainResponse;
import com.vt.cms.campain.application.service.port.CampaignProductPort;
import com.vt.cms.campain.domain.enity.CampainProduct;
import com.vt.cms.campain.domain.repository.CampainProductRepository;
import com.vt.cms.campain.domain.repository.CampainRepository;
import com.vt.cms.model.dto.page.PageInfo;
import com.vt.cms.model.dto.page.PagingResponse;
import com.vt.cms.order.application.dto.request.*;
import com.vt.cms.order.application.dto.response.*;
import com.vt.cms.order.application.service.BuyerOrderService;
import com.vt.cms.order.application.service.port.CampaignPort;
import com.vt.cms.order.domain.entity.Order;
import com.vt.cms.order.domain.entity.OrderActionLog;
import com.vt.cms.order.domain.entity.OrderItem;
import com.vt.cms.order.domain.entity.OrderTracking;
import com.vt.cms.order.domain.enums.*;
import com.vt.cms.order.domain.repository.OrderActionLogRepository;
import com.vt.cms.order.domain.repository.OrderItemRepository;
import com.vt.cms.order.domain.repository.OrderRepository;
import com.vt.cms.order.domain.repository.OrderTrackingRepository;
import com.vt.cms.payment.domain.enums.PaymentMethod;
import com.vt.cms.product.application.dto.response.SkuResponse;
import com.vt.cms.product.domain.entity.Product_Sku;
import com.vt.cms.product.domain.repository.ProductRepository;
import com.vt.cms.product.domain.repository.ProductSkuRepository;
import com.vt.cms.tracking.application.service.TrackingService;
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

  public BuyerOrderServiceImpl(
      OrderTrackingRepository orderTrackingRepository,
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
      TrackingService trackingService1) {
    this.orderTrackingRepository = orderTrackingRepository;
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
  }

  @Override
  public void uploadOrderStatus(
      List<Integer> orderId, OrderStatus orderStatus, OrderSubStatus orderSubStatus) {

    orderRepository.uploadstatus(orderId, orderStatus, orderSubStatus);
  }

  @Override
  public BaseResponse<PagingResponse<List<OrderResponse>>> listOrder(Pagerequest pagerequest) {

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

  // TODO: Xử lý validate tạo đơn hàng
  //
  //  private void validateCreateOrder(
  //          Set<Integer> uniqueCampaignIds,
  //          Set<Integer> uniqueSkuIds,
  //          List<CampainResponse> campaignInfos,
  //          List<CampaignProductResponse> campaignProductInfos,
  //          CreateOrderRequest request) {
  //    Set<Integer> uniqueProductIds = getUniqueProductIds(request.getOrders());
  //
  //    checkExistsCampaign(uniqueCampaignIds, campaignInfos);
  //    checkExistsProduct(uniqueProductIds, campaignProductInfos);
  //    checkExistsSku(uniqueSkuIds, campaignProductInfos);
  //    checkCampaignExpired(campaignInfos, campaignProductInfos, null);
  //    checkInsufficientStock(request.getOrders(), null, campaignProductInfos);
  //    checkTotalAmount(request, campaignProductInfos);
  //  }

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
      BigDecimal shippingFeeMap,
      Map<Integer, SkuResponse> skuResMap,
      Integer userId) {
    for (int i = 0; i < orderRequests.size(); i++) {
      // ToDO  BigDecimal shippingFee = shippingFeeMap.getOrDefault(i, BigDecimal.ZERO);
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
      System.out.println("items:" + items);
      Integer itemQuantity = items.stream().map(OrderItem::getQuantity).reduce(0, Integer::sum);
      BigDecimal itemTotal =
          items.stream().map(OrderItem::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
      Integer totalWeight = items.stream().map(OrderItem::getTotalWeight).reduce(0, Integer::sum);
      order.setTotalPrice(itemTotal);
      order.setTotalWeight(totalWeight);
      order.setTotalQuantity(itemQuantity);
      order.setTotalPayment(itemTotal);
      order.setShippingFee(BigDecimal.valueOf(0)); // phi van chuyen: shippingFee
      orders.add(order);
      orderItemMap.put(i, items);
    }
  }

  // TODO  Tính phí vân chuyển đơn hàng

  //  private Map<Integer, BigDecimal> calculateShippingFees(
  //          Map<Integer, SkuResponse> skuResMap, CreateOrderRequest request) {
  //    Map<Integer, BigDecimal> shippingFeeMap = new HashMap<>();
  //    String requestId = RequestUtils.extractRequestId();
  //
  //    for (int i = 0; i < request.getOrders().size(); i++) {
  //      CreateOrderRequest.OrderRequest orderReq = request.getOrders().get(i);
  //
  //      BigDecimal totalItemPrice = BigDecimal.ZERO;
  //      int totalWeight = 0;
  //
  //      for (CreateOrderRequest.OrderItemRequest item : orderReq.getItems()) {
  //        BigDecimal price = skuResMap.get(item.getSkuId()).getPriceDiscount();
  //        totalItemPrice =
  // totalItemPrice.add(price.multiply(BigDecimal.valueOf(item.getQuantity())));
  //
  //        ProductSkuRes skuRes = skuResMap.get(item.getSkuId());
  //        if (skuRes != null) {
  //          totalWeight += (skuRes.getWeightGram() * item.getQuantity());
  //        }
  //      }
  //
  //      ShippingPerServiceRequest vtpReq =
  //              buildVtpRequest(orderReq, request.getShipping(), totalWeight, totalItemPrice);
  //      log.info("ShppingPersServiceRequest: {}", JsonUtils.toJson(vtpReq));
  //
  //      BigDecimal fee =
  //              shippingPartnerGateway.getShippingPerService(requestId, vtpReq).getMoneyTotal();
  //      shippingFeeMap.put(i, fee != null ? fee : BigDecimal.ZERO);
  //    }
  //    return shippingFeeMap;
  //  }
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
    System.out.println("Check 123" + campaignProductInfos);
    // Build map SKU
    Map<Integer, SkuResponse> skuResMap = buildSkuResMap(uniqueSkuIds, uniqueCampaignIds);
    // TODO Tính phí vận chuyển
    // Map<Integer, BigDecimal> shippingFeeMap = calculateShippingFees(skuResMap, orderRequests);

    // TODO  Check validate
    // validateCreateOrder(uniqueCampaignIds, uniqueSkuIds, campaignInfos, campaignProductInfos,
    // orderRequests);

    // chuyển List thành Map để tra cứu nhanh hơn.
    Map<Integer, CampaignProductResponse> skuCampaignInfoMap =
        buildSkuInCampaignMap(campaignProductInfos);
    Map<Integer, CampainResponse> campaignInfoMap = buildCampaignMap(campaignInfos);
    BigDecimal shippingFeeMap = BigDecimal.valueOf(0); // TODO: Giả lập phí =0
    List<Order> orders = new ArrayList<>();
    Map<Integer, List<OrderItem>> orderItemMap = new HashMap<>();
    buildOrders(
        orderRequests,
        skuCampaignInfoMap,
        orders,
        orderItemMap,
        campaignInfoMap,
        shippingFeeMap,
        skuResMap,
        userId);
    int savedOrders = orderRepository.saveAll(orders);
    List<Integer> orderIds = orders.stream().map(Order::getOrderId).toList();

    List<OrderItem> orderItems = buildOrderItem(orders, orderItemMap);
    // Cập nhật kho campain khi mua sản phẩm
    decreaseStock(orderRequests, orderItems, campaignProductInfos);
    orderItemRepository.saveAll(orderItems);
    // Ghi vào bảng order_action log
    writeLogOrder(orders);
    // Ghi vào hành trình đơn hàng với đơn chờ thanh toán
    trackingService.createtracking(orderIds, OrderTrackingStatus.S001);
    OrderCreateResponse response = new OrderCreateResponse();
    response.setOrderId(orderIds);
    response.setTotal_payment(createorderRequest.getTotalAmount());
    response.setPayment_method(PaymentMethod.QR);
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
  public void cancelorder(OrderCancelRequest request, Integer userId, CancelSource cancelSource) {
    Order order = orderRepository.getOrderById(request.getOrderId());
    // tạo 1 biến check đơn đã thanh toán chưa
    boolean isPad = order.getOrderStatus() != OrderStatus.WAIT_PAYMENT;
    /* CampaignProductProjection campaign = repositoryCampaign.findProductByCampaignId(order.getCampaignId());
    if (order.getOrderStatus() == OrderStatus.CANCELLED && campaign.getStatus() == CampaignStatus.FINISHED) {
      List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getId());
      for (OrderItem item : orderItems) {
        ProductSku sku = productSkuRepository.findById(item.getSkuId()).orElse(null);
        if (sku != null) {
          sku.setStock(sku.getStock() + item.getQuantity());
          productSkuRepository.save(sku);
        }
      }
    }*/
    System.out.println("cancelSource" + cancelSource);
    restoreCampaignProductStock(order); // Cập nhật lại kho campain product
    restoreCampaignStock(order); // Cập nhật lại kho campain
    // Cập nhật đơn hàng về CANCEL
    uploadOrderCancel(order, request, userId, cancelSource);
    // Ghi vào hành trình đơn haàng
    trackingService.createtracking(List.of(request.getOrderId()), OrderTrackingStatus.S007);
    // Ghi vào log lịch sử tác động
    writeLogOrderCancel(request);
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
    // Lấy ra số lượng đã mua của từng sku trong bảng orderitem
    List<OrderItem> orderItems = orderItemRepository.findorderitem1(order.getOrderId());
    System.out.println("Orderitemss" + orderItems);
    // lấy ra được thông tin id campainproduct để cộng lại
    Map<Integer, Integer> restoreMap =
        orderItems.stream()
            .collect(
                Collectors.groupingBy(
                    OrderItem::getSkuId, Collectors.summingInt(OrderItem::getQuantity)));
    restoreMap.forEach((skuId, quantity) -> {
      // TODO Check lại sao không dùng được qua port
      campainProductRepository.restoreStock(skuId, quantity);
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
              "Admin hủy đơn",
              "Admin hủy đơn vì lý do " + reason);

      case CAMPAIGN ->
          new CancelHistoryConfig(
              RoleAction.SYSTEM,
              TypePersonCancel.SELLER,
              OrderTrackingStatus.S010,
              "Seller hủy đơn",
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
    System.out.println("CancelSource" + cancelSource); // CAMPAIGN
    List<Integer> orderIds = items.stream().map(OrderCancelRequest::getOrderId).distinct().toList();
    System.out.println("orderIds" + orderIds);
    List<Order> orders = orderRepository.getOrderByIdd(orderIds);
    System.out.println("orders" + orders); // Dừng ở bước này trả ra null
    Map<Integer, Order> orderMap =
        orders.stream()
            .collect(Collectors.toMap(Order::getOrderId, Function.identity(), (a, b) -> a));
    System.out.println("orderMap" + orderMap);
    for (OrderCancelRequest item : items) {
      Integer orderId = item.getOrderId();
      String reason = item.getNotecancel();
      Order order = orderMap.get(item.getOrderId());
      // Cập nhật trạng thái đơn hàng
      uploadOrderCancel(order, item, userId, cancelSource);
      // Cập nhật tồn kho cho campain product và campain
    }
    writeCancelHistory(orders, cancelSource);
  }

  private void writeCancelHistory(List<Order> orders, CancelSource source) {
    for (Order order : orders) {
      CancelHistoryConfig config = getCancelHistoryConfig(source, order.getNotecancel());
      OrderActionLog orderActionLog = new OrderActionLog();
      orderActionLog.setOrder_id(order.getOrderId());
      orderActionLog.setAction(config.action());
      orderActionLog.setRole_action(config.roleAction().toString());
      orderActionLog.setDescription(config.description());
      orderActionLogRepository.saveorder(orderActionLog);
    }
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

  public void uploadOrderCancel(
      Order order, OrderCancelRequest request, Integer userId, CancelSource cancelSource) {
    System.out.println("CancelSource1" + cancelSource);
    order.setNotecancel(request.getNotecancel());
    order.setOrderStatus(OrderStatus.CANCELLED);
    order.setCancelAt(LocalDateTime.now());
    // order.setOrder_status(paid ? OrderStatus.REFUND_PENDING : OrderStatus.CANCELLED);
    order.setTypeCancel(cancelSource);
    order.setCancelledBy(userId.toString());
    System.out.println("order12" + order.getTypeCancel());
    orderRepository.uploadOrderCancel(order);
  }

  private void writeLogOrderCancel(OrderCancelRequest request) {
    String role = "Buyer";
    String action = "Đơn hàng bị huỷ vì" + request.getNotecancel();
    String description = "Đơn hàng bị huỷ vì" + request.getNotecancel();

    OrderActionLog orderActionLog = new OrderActionLog();
    orderActionLog.setOrder_id(request.getOrderId());
    orderActionLog.setAction(action);
    orderActionLog.setRole_action(role);
    orderActionLog.setDescription(description);
    orderActionLogRepository.saveorder(orderActionLog);
  }

  // Hàm ghi vào lịch sử tác động đơn hàng khi đơn ch thanh toán
  private void writeLogOrder(List<Order> orders) {
    String role = "Buyer";
    String action = "Đơn hàng đã được đặt";
    String description = "Đơn hàng đã được đặt";
    for (Order order : orders) {
      OrderActionLog orderActionLog = new OrderActionLog();
      orderActionLog.setOrder_id(order.getOrderId());
      orderActionLog.setAction(action);
      orderActionLog.setRole_action(role);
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
        System.out.println("campainID" + campaignId);
        System.out.println("totalquantity" + totalQuantity);
        campaignPort.decreaseTotalStock(campaignId, totalQuantity);
      } catch (Exception e) {
        System.out.println("Loi" + e.getMessage());
        System.out.println("Loi" + e.getStackTrace());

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
