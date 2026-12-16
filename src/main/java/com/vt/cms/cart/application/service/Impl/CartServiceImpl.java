package com.vt.cms.cart.application.service.Impl;

import com.vt.cms.cart.application.dto.req.AddCartRequest;
import com.vt.cms.cart.application.dto.req.DeleteRequest;
import com.vt.cms.cart.application.service.CartService;
import com.vt.cms.cart.domain.entity.Cart;
import com.vt.cms.cart.domain.entity.CartItem;
import com.vt.cms.cart.domain.repository.CartItemRepository;
import com.vt.cms.cart.domain.repository.CartRepository;
import com.vt.cms.product.domain.entity.Product;
import com.vt.cms.product.domain.entity.Product_Sku;
import com.vt.cms.product.domain.repository.ProductRepository;
import com.vt.cms.product.domain.repository.ProductSkuRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartServiceImpl implements CartService {

  private final CartRepository cartRepository;
  private final CartItemRepository cartItemRepository;
  private final ProductRepository productRepository;
  private final ProductSkuRepository productSkuRepository;

  public CartServiceImpl(
      CartRepository cartRepository,
      CartItemRepository cartItemRepository,
      ProductRepository productRepository,
      ProductSkuRepository productSkuRepository) {
    this.cartRepository = cartRepository;
    this.cartItemRepository = cartItemRepository;
    this.productRepository = productRepository;
    this.productSkuRepository = productSkuRepository;
  }

  @Override
  @Transactional
  public void addToCart(AddCartRequest request) {
    if (request == null || request.getProduct_id() == null) {
      throw new IllegalArgumentException("Product ID is required");
    }
    if (request.getQuantity() == null || request.getQuantity() <= 0) {
      throw new IllegalArgumentException("Quantity must be greater than 0");
    }
    if (request.getSku_id() == null) {
      throw new IllegalArgumentException("SKU ID is required");
    }

    // TODO: Replace this fallback with the authenticated user ID when the API is connected to auth.
    Integer userId = 1;
    Product product = productRepository.getProductById(request.getProduct_id());
    if (product == null || !"false".equalsIgnoreCase(product.getIsDeleted())) {
      throw new IllegalArgumentException("Product does not exist");
    }

    Product_Sku sku = productSkuRepository.findNotDeletedById(request.getSku_id());
    if (sku == null || !request.getProduct_id().equals(sku.getProduct_id())) {
      throw new IllegalArgumentException("SKU does not belong to the requested product");
    }

    Cart cart = cartRepository.findByUserId(userId);
    if (cart == null) {
      cart = new Cart();
      cart.setUserId(userId);
      cartRepository.insertCart(cart);
    }

    CartItem item = cartItemRepository.findBySkuAndCart(cart.getId(), sku.getId());
    if (item == null) {
      item = new CartItem();
      item.setCartId(cart.getId());
      item.setProductId(product.getId());
      item.setSkuId(sku.getId());
      item.setProductName(product.getName());
      item.setProductPrice(sku.getPrice());
      item.setQuantity(request.getQuantity());
      cartItemRepository.insertCartItem(item);
    } else {
      item.setQuantity(item.getQuantity() + request.getQuantity());
      cartItemRepository.updateCartItem(item);
    }
  }

  @Override
  public Cart getCart(Integer userId) {
    Cart cart = cartRepository.findByUserId(userId);
    if (cart == null) {
      Cart emptyCart = new Cart();
      emptyCart.setUserId(userId);
      emptyCart.setItems(List.of());
      return emptyCart;
    }
    cart.setItems(cartItemRepository.finByCartId(cart.getId()));
    return cart;
  }

  @Override
  public int getCartItemCount(Integer userId) {
    Cart cart = cartRepository.findByUserId(userId);
    return cart == null ? 0 : cartItemRepository.getCartItemCountById(cart.getId());
  }

  @Override
  @Transactional
  public int deleteproductAndCart(DeleteRequest request) {
    if (request == null || request.getUserid() == null
        || request.getProductids() == null || request.getProductids().isEmpty()) {
      throw new IllegalArgumentException("User ID and product IDs are required");
    }
    Cart cart = cartRepository.findByUserId(request.getUserid());
    if (cart == null) {
      return 0;
    }
    return cartItemRepository.deleteProductCart(request.getProductids(), cart.getId());
  }
}
