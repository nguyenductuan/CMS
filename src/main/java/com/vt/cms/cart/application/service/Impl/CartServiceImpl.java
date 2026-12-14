package com.vt.cms.cart.application.service.Impl;

import com.vt.cms.cart.application.dto.req.AddCartRequest;
import com.vt.cms.cart.application.service.CartService;
import com.vt.cms.cart.domain.entity.Cart;

public class CartServiceImpl implements CartService {
  @Override
  public void addToCart(AddCartRequest request) {
    if (request.getProduct_id() == null) {
      throw new BadRequestException("Product ID is required");
    }

    if (request.getQuantity() == null || request.getQuantity() <= 0) {
      throw new BadRequestException("Quantity must be greater than 0");
    }
    Integer userId = 1;

    Cart cart = cartRepository.findByUserId(userId).orElseGet(() -> createCart(userId));

    BigDecimal finalPrice;

    if (campaignId != null) {
      finalPrice = campaign.getDiscountPrice();
    } else {
      finalPrice = sku.getPrice();
    }

    Optional<CartItem> existingItem =
        cartItemRepository.findByCartIdAndProductIdAndSkuIdAndCampaignId(
            cart.getId(), product.getId(), sku.getId(), campaignId);

    CartItem item = existingItem.get();

    item.setQuantity(item.getQuantity() + request.getQuantity());

    item.setPriceCampaign(priceCampaign);
    item.setPriceCampaignDiscount(finalPrice);

    cartItemRepository.save(item);

    CartItem item = new CartItem();

    item.setCartId(cart.getId());
    item.setProductId(product.getId());
    item.setSkuId(sku.getId());
    item.setCampaignId(campaignId);
    item.setQuantity(request.getQuantity());

    item.setPriceCampaign(priceCampaign);
    item.setPriceCampaignDiscount(finalPrice);

    cartItemRepository.save(item);
  }
}
