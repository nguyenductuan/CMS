package com.vt.cms.mapper;

import com.vt.cms.account.domain.enity.User;
import com.vt.cms.cart.application.dto.resp.CartResponse;
import com.vt.cms.cart.domain.entity.Cart;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface Modelmapper {

  /** Chuyển đổi dữ liệu convertusers. Tham số và kết quả tuân theo chữ ký phương thức. */
  List<User> convertusers(List<User> user);

  /** Thực hiện xử lý fin by user id. Tham số và kết quả tuân theo chữ ký phương thức. */
  CartResponse finByUserId(Cart cart);

  // ProductResponse convertProduct(Product product);

  // ShippingResponse convertShippingId(Shipping shipping);

  /** Chuyển đổi dữ liệu convert order. Tham số và kết quả tuân theo chữ ký phương thức. */
  //    OrderResponse convertOrder(OrderResponse order);

}
