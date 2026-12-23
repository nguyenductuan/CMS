package com.vt.cms.base.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse {

  private int code;
  private String message;
  private Object data;
  private Map<String, String> errors;

  // Thành công
  /** Phương thức apiressponse hỗ trợ thao tác với dữ liệu phản hồi API. */
  public ApiResponse(int code, String message) {
    this.code = code;
    this.message = message;
  }

  // Có data
  /** Phương thức apiressponse hỗ trợ thao tác với dữ liệu phản hồi API. */
  public ApiResponse(int code, String message, Object data) {
    this.code = code;
    this.message = message;
    this.data = data;
    this.errors = null;
  }

  // Có errors
  /** Phương thức apiressponse hỗ trợ thao tác với dữ liệu phản hồi API. */
  public ApiResponse(int code, String message, Map<String, String> errors) {
    this.code = code;
    this.message = message;
    this.data = null;
    this.errors = errors;
  }
}
