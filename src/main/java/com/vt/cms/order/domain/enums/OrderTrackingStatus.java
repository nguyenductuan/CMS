package com.vt.cms.order.domain.enums;

import com.vt.cms.Exception.BusinessException;
import com.vt.cms.base.enums.MessageCode;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Mã sự kiện tracking nhận từ đơn vị vận chuyển. Các mã được đặt tên theo đúng mã tracking để thuận
 * tiện đối chiếu callback.
 */
@Getter
@AllArgsConstructor
public enum OrderTrackingStatus {
  S001(
      "001",
      OrderStatus.WAIT_PAYMENT,
      "Khách hàng tạo đơn trên hệ thống F2C, đơn hàng đang chờ thanh toán"),
  S002("002", OrderStatus.WAIT_PAYMENT, "Đơn sinh mã thanh toán thất bại, Đang chờ thanh toán lại"),
  S003(
      "003",
      OrderStatus.CANCELLED,
      "Đơn hàng quá hạn thanh toán, đã được hủy bởi F2C sau khi hết hạn thanh toán"),
  S005("005", OrderStatus.WAIT_SHIPPING, "Nhà bán đang chuẩn bị hàng"),
  S006("006", OrderStatus.CANCELLED, "Đơn hàng được hủy bởi Seller"),
  S007("007", OrderStatus.CANCELLED, "Đơn hàng được hủy bởi khách hàng"),
  S008(
      "008",
      OrderStatus.WAIT_SHIPPING,
      "Nhà bán chuẩn bị hàng thành công, đang chờ đơn vị vận chuyển"),
  S009("009", OrderStatus.CANCELLED, "Đơn hàng được hủy bởi admin"),
  S010("010", OrderStatus.CANCELLED, "Đơn hàng được hủy bởi hệ thống"),
  S101("101", OrderStatus.CANCELLED, "Đơn hàng được hủy bởi VTP"),
  S102("102", OrderStatus.WAIT_SHIPPING, "Lấy hàng thất bại"),
  S103("103", OrderStatus.WAIT_SHIPPING, "Đơn hàng giao cho bưu cục"),
  S104("104", OrderStatus.WAIT_SHIPPING, "Đơn hàng đã giao cho bưu tá"),
  S200("200", OrderStatus.SHIPPING, "ViettelPost đã tiếp nhận vận đơn"),
  S201("201", OrderStatus.CANCELLED, "Đơn hàng được hủy bởi VTP"),
  S202("202", OrderStatus.SHIPPING, "Đơn hàng đã đến Việt Nam - chưa thông quan"),
  S300("300", OrderStatus.SHIPPING, "Đơn hàng đã đến Việt Nam"),
  S320("320", OrderStatus.SHIPPING, "Đang vận chuyển - Đơn hàng đang trên đường tới bưu cục"),
  S410("410", OrderStatus.SHIPPING, "Đang vận chuyển - Đơn hàng đã đến bưu cục"),
  S400("400", OrderStatus.SHIPPING, "Đang vận chuyển - Đơn hàng đã đến bưu cục"),
  S500("500", OrderStatus.SHIPPING, "Đang giao hàng - Đơn hàng đang trên đường giao tới bạn"),
  S501("501", OrderStatus.DELIVERED, "Giao hàng thành công"),
  S507("507", OrderStatus.SHIPPING, "Đang giao hàng"),
  S508("508", OrderStatus.SHIPPING, "Đang giao hàng"),
  S509("509", OrderStatus.SHIPPING, "Đang giao hàng"),
  S516("516", OrderStatus.SHIPPING, "Chờ đền bù"),
  S517("517", OrderStatus.SHIPPING, "Đã đền bù"),
  S510("510", OrderStatus.COMPLETED, "Người mua đã nhận được hàng"),
  R003("R003", OrderStatus.DELIVERED, "Seller từ chối yêu cầu Trả hàng/Hoàn tiền"),
  R013("R013", OrderStatus.DELIVERED, "Admin từ chối yêu cầu Trả hàng/Hoàn tiền"),
  R004("R004", OrderStatus.DELIVERED, "Người mua huỷ yêu cầu Trả hàng/Hoàn tiền"),
  R008("R008", OrderStatus.DELIVERED, "Sàn đã hủy yêu cầu Trả hàng/Hoàn tiền");

  public static final Set<OrderTrackingStatus> CANCELLABLE_STATUSES =
      EnumSet.of(S103, S104, S001, S002, S005, S008);

  private final String value;
  private final OrderStatus orderStatus;
  private final String buyerMsg;

  public static OrderTrackingStatus fromEvtpStatus(String evtpStatus) {
    return Arrays.stream(values())
        .filter(status -> status.getValue().equals(evtpStatus))
        .findFirst()
        .orElseThrow(() -> new BusinessException(MessageCode.STATUS_PARTNER_INVALID));
  }
}
