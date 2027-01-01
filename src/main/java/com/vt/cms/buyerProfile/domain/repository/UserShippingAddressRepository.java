package com.vt.cms.buyerProfile.domain.repository;

import com.vt.cms.buyerProfile.domain.entity.ShippingAddress;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserShippingAddressRepository {

  boolean existsByUserId(@Param("userId") Integer userId);

  List<ShippingAddress> findAllByUserIdOrderByIdDesc(@Param("userId") Integer userId);

  int insert(@Param("address") ShippingAddress address);
}
