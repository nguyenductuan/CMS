package com.vt.cms.buyerProfile.application.service;

import com.vt.cms.account.domain.enity.User;
import com.vt.cms.account.domain.repository.UserRepository;
import com.vt.cms.buyerProfile.application.dto.AddShippingAddressRequest;
import com.vt.cms.buyerProfile.application.dto.ShippingAddressResponse;
import com.vt.cms.buyerProfile.domain.entity.ShippingAddress;
import com.vt.cms.buyerProfile.domain.repository.UserShippingAddressRepository;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BuyerProfileService {

  private final UserRepository userRepository;
  private final UserShippingAddressRepository shippingAddressRepository;

  @Transactional
  public ShippingAddressResponse addShippingAddress(
      Integer userId, AddShippingAddressRequest request) {
    var user = requireBuyer(userId);

    if (!shippingAddressRepository.existsByUserId(userId)
        && user.getAddress() != null
        && !user.getAddress().isBlank()) {
      ShippingAddress legacyAddress = new ShippingAddress();
      legacyAddress.setUserId(userId);
      legacyAddress.setReceiverName(user.getName());
      legacyAddress.setReceiverPhone(user.getPhone());
      legacyAddress.setAddress(user.getAddress());
      if (shippingAddressRepository.insert(legacyAddress) != 1) {
        throw new IllegalStateException("Không thể chuyển địa chỉ nhận hàng hiện tại");
      }
    }

    String receiverName = request.receiverName().trim();
    String receiverPhone = request.receiverPhone().trim();
    String address = request.address().trim();

    ShippingAddress shippingAddress = new ShippingAddress();
    shippingAddress.setUserId(userId);
    shippingAddress.setReceiverName(receiverName);
    shippingAddress.setReceiverPhone(receiverPhone);
    shippingAddress.setAddress(address);

    if (shippingAddressRepository.insert(shippingAddress) != 1) {
      throw new IllegalStateException("Không thể lưu địa chỉ nhận hàng");
    }
    return toResponse(shippingAddress);
  }

  @Transactional(readOnly = true)
  public List<ShippingAddressResponse> getShippingAddresses(Integer userId) {
    var user = requireBuyer(userId);
    List<ShippingAddress> addresses =
        shippingAddressRepository.findAllByUserIdOrderByIdDesc(userId);

    if (addresses.isEmpty() && user.getAddress() != null && !user.getAddress().isBlank()) {
      ShippingAddress legacyAddress = new ShippingAddress();
      legacyAddress.setUserId(userId);
      legacyAddress.setReceiverName(user.getName());
      legacyAddress.setReceiverPhone(user.getPhone());
      legacyAddress.setAddress(user.getAddress());
      return List.of(toResponse(legacyAddress));
    }

    return addresses.stream().map(this::toResponse).toList();
  }

  private User requireBuyer(Integer userId) {
    var user = userRepository.detailUser(userId);
    if (user == null || !Objects.equals(user.getRole(), "BUYER")) {
      throw new IllegalStateException("Không tìm thấy tài khoản BUYER");
    }
    return user;
  }

  private ShippingAddressResponse toResponse(ShippingAddress address) {
    ShippingAddressResponse response = new ShippingAddressResponse();
    response.setId(address.getId());
    response.setReceiverName(address.getReceiverName());
    response.setReceiverPhone(address.getReceiverPhone());
    response.setAddress(address.getAddress());
    response.setProvince(address.getProvince());
    response.setDistrict(address.getDistrict());
    response.setWard(address.getWard());
    response.setUserId(address.getUserId());
    response.setAddressDetail(address.getAddressDetail());
    response.setIsDefault(address.getIsDefault());
    return response;
  }
}
