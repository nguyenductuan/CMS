package com.vt.cms.cart.application.service;

import com.vt.cms.cart.application.dto.req.AddCartRequest;
import com.vt.cms.cart.application.dto.req.DeleteRequest;
import com.vt.cms.cart.domain.entity.Cart;

public interface CartService {
  void addToCart(AddCartRequest request, Integer userId);

  Cart getCart(Integer userId);

  int getCartItemCount(Integer userId);

  int deleteproductAndCart(DeleteRequest request);
}
