package com.vt.cms.cart.domain.repository;

import com.vt.cms.cart.domain.entity.Cart;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CartRepository {

  @Insert("INSERT INTO cart (user_id) VALUES (#{userId})")
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insertCart(Cart cart);

  @Select("SELECT id, user_id AS userId FROM cart WHERE user_id = #{userId} LIMIT 1")
  Cart findByUserId(@Param("userId") Integer userId);
}
