package com.vt.cms.buyerProfile.domain.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vt.cms.buyerProfile.domain.entity.ShippingAddress;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
class UserShippingAddressRepositoryTest {

  @Autowired private UserShippingAddressRepository repository;

  @Test
  @Transactional
  void insertAndFindShippingAddressByUserId() {
    int userId = Integer.MAX_VALUE;
    String addressText = "test-" + UUID.randomUUID();
    ShippingAddress address = new ShippingAddress();
    address.setUserId(userId);
    address.setReceiverName("Integration Test");
    address.setReceiverPhone("0900000000");
    address.setAddress(addressText);

    assertEquals(1, repository.insert(address));
    assertNotNull(address.getId());
    assertTrue(repository.existsByUserId(userId));

    var results = repository.findAllByUserIdOrderByIdDesc(userId);
    assertEquals(1, results.size());
    assertEquals(address.getId(), results.get(0).getId());
    assertEquals(addressText, results.get(0).getAddress());
  }
}
