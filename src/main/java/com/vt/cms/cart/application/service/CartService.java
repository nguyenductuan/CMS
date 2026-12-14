package com.vt.cms.cart.application.service;

import com.vt.cms.cart.application.dto.req.AddCartRequest;

public interface CartService {
  void addToCart(AddCartRequest request);
}
