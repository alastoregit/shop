package kg.shop.alastore.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kg.shop.alastore.request.AuthRequest;
import kg.shop.alastore.request.RegisterRequest;
import kg.shop.alastore.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(AuthRequest request, HttpServletRequest servletRequest, HttpServletResponse servletResponse);
    void logout(HttpServletRequest servletRequest);
}