package com.vt.cms.cart.application.dto.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.Data;

@Data
public class DeleteRequest {

  @NotNull(message = "User ID is required")
  @Positive(message = "User ID must be greater than zero")
  private Integer userid;

  @NotEmpty(message = "Product ID list must not be empty")
  private List<@NotNull @Positive(message = "Product ID must be greater than zero") Integer>
      productids;
}
