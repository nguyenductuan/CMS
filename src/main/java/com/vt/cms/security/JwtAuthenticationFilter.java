package com.vt.cms.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.vt.cms.account.application.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
  public static final String USER_ID_ATTRIBUTE = "authenticatedUserId";
  public static final String USERNAME_ATTRIBUTE = "authenticatedUsername";
  public static final String ROLE_ATTRIBUTE = "authenticatedRole";

  private static final Set<String> PROTECTED_PATHS =
      Set.of(
          "/v1/product/",
          "/v1/campain/",
          "/v1/b/order/",
          "v1/b/payment/",
          "/internal/webhooks/",
          "/b/v1/order/",
          "/s/v1/order/",
          "/v1/cart/",
          "/v1/buyer/",
          "/warehouses/");

  private final JwtService jwtService;

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getServletPath();
    // Cho phép webhook mock không cần JWT
    if ("POST".equalsIgnoreCase(request.getMethod()) && "/internal/webhooks/status".equals(path)) {
      return true;
    }

    if ("/v1/auth/login".equals(path) || "/v1/user/create".equals(path)) {
      return true;
    }

    return PROTECTED_PATHS.stream()
        .noneMatch(prefix -> prefix.endsWith("/") ? path.startsWith(prefix) : path.equals(prefix));
    //    if ("/v1/auth/login".equals(path) || "/v1/user/create".equals(path)) return true;
    //    return PROTECTED_PATHS.stream()
    //        .noneMatch(prefix -> prefix.endsWith("/") ? path.startsWith(prefix) :
    // path.equals(prefix));
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String header = request.getHeader("Authorization");
    if (header == null || !header.startsWith("Bearer ") || header.substring(7).isBlank()) {
      unauthorized(response, "Vui lòng gửi JWT trong header Authorization: Bearer <token>");
      return;
    }
    try {
      DecodedJWT jwt = jwtService.verify(header.substring(7).trim());
      String role = jwt.getClaim("role").asString();
      Integer userId = jwt.getClaim("userId").asInt();
      String username = jwt.getClaim("username").asString();

      if (userId == null || username == null || role == null) {
        unauthorized(response, "JWT thiếu thông tin tài khoản hoặc quyền");
        return;
      }

      String path = request.getServletPath();
      request.setAttribute(USER_ID_ATTRIBUTE, userId);
      request.setAttribute(USERNAME_ATTRIBUTE, username);
      request.setAttribute(ROLE_ATTRIBUTE, role);
      String method = request.getMethod();

      if (!hasPermission(path, method, role)) {
        forbidden(response, "Bạn không có quyền thực hiện chức năng này");
        return;
      }
      filterChain.doFilter(request, response);
    } catch (JWTVerificationException | IllegalStateException ex) {
      unauthorized(response, "JWT không hợp lệ hoặc đã hết hạn");
    }
  }

  private boolean hasPermission(String path, String method, String role) {
    if (path.startsWith("/v1/buyer/")) {
      return "BUYER".equals(role);
    }
    if (path.matches("/v1/product/approve/\\d+") && "PUT".equalsIgnoreCase(method)) {
      return "ADMIN".equals(role);
    }
    if (path.matches("/v1/product/reject/\\d+") && "PUT".equalsIgnoreCase(method)) {
      return "ADMIN".equals(role);
    }
    if (path.matches("/v1/product/deleteProduct/\\d+") && "DELETE".equalsIgnoreCase(method)) {
      return "ADMIN".equals(role) || "SELLER".equals(role);
    }
    if (path.matches("/v1/product/editProduct/\\d+") && "PUT".equalsIgnoreCase(method)) {
      return "ADMIN".equals(role) || "SELLER".equals(role);
    }
    if (path.matches("/v1/product/detail/\\d+") && "GET".equalsIgnoreCase(method)) {
      return "ADMIN".equals(role) || "SELLER".equals(role);
    }
    if ("/v1/product/addProduct".equals(path) && "POST".equalsIgnoreCase(method)) {
      return "ADMIN".equals(role) || "SELLER".equals(role);
    }
    return true;
  }

  private void unauthorized(HttpServletResponse response, String message) throws IOException {
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType("application/json;charset=UTF-8");
    response.getWriter().write("{\"message\":\"" + message + "\"}");
  }

  private void forbidden(HttpServletResponse response, String message) throws IOException {
    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
    response.setContentType("application/json;charset=UTF-8");
    response.getWriter().write("{\"message\":\"" + message + "\"}");
  }
}
