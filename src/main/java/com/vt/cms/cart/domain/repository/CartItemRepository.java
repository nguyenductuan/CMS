package com.vt.cms.cart.domain.repository;

import com.vt.cms.cart.domain.entity.CartItem;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CartItemRepository {

  @Insert(
      "INSERT INTO cart_item (cart_id, product_id, sku_id, quantity,price_campaign,"
          + "price_campaign_discount,campaign_end_time,campaign_id,created_at) "
          + "VALUES (#{cartId}, #{productId}, #{skuId}, #{quantity}, "
          + "#{priceCampaign}, #{priceCampaignDiscount}, #{campaignEndTime}, #{campaignId},NOW())")
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insertCartItem(CartItem cartItem);

  @Select(
      "SELECT ci.id, ci.cart_id AS cartId, ci.product_id AS productId, "
          + "ci.sku_id AS skuId, ci.quantity, p.name AS productName, ps.price AS productPrice"
          + "FROM cart_item ci JOIN products p ON p.id = ci.product_id "
          + "JOIN product_sku ps ON ps.id = ci.sku_id "
          + "WHERE ci.cart_id = #{cartId} AND ci.sku_id = #{skuId} LIMIT 1")
  CartItem findBySkuAndCart(@Param("cartId") int cartId, @Param("skuId") int skuId);

  @Update("UPDATE cart_item SET quantity = #{quantity} WHERE id = #{id}")
  int updateCartItem(CartItem cartItem);

  @Select(
      "SELECT ci.id, ci.cart_id AS cartId, ci.product_id AS productId,ci.campaign_id,ci.campaign_end_time , ci.sku_id AS skuId, ci.quantity, p.name AS productName, ci.price_campaign AS priceCampaign,"
          + " ci.price_campaign_discount AS priceCampaignDiscount FROM cart_item ci JOIN products p ON p.id = ci.product_id WHERE ci.cart_id = #{cartId}")
  List<CartItem> finByCartId(@Param("cartId") int cartId);

  @Delete({
    "<script>",
    "DELETE FROM cart_item WHERE cart_id = #{cartId} AND product_id IN",
    "<foreach collection='productIds' item='productId' open='(' separator=',' close=')'>",
    "#{productId}",
    "</foreach>",
    "</script>"
  })
  int deleteProductCart(
      @Param("productIds") List<Integer> productIds, @Param("cartId") Integer cartId);

  @Select("SELECT COALESCE(SUM(quantity), 0) FROM cart_item WHERE cart_id = #{cartId}")
  int getCartItemCountById(@Param("cartId") int cartId);
}
