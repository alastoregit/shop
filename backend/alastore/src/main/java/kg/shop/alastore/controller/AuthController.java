package kg.shop.alastore.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kg.shop.alastore.request.AuthRequest;
import kg.shop.alastore.request.RegisterRequest;
import kg.shop.alastore.response.AuthResponse;
import kg.shop.alastore.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "api/v1/auth", produces = MediaType.APPLICATION_JSON_VALUE)
//@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
@Tag(name = "auth", description = "REST API для аутентификации пользователя")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(description = "Аутентификация работника")
    @ApiResponse(responseCode = "200", description = "Регистрация пройдена", content = @Content(schema = @Schema(implementation = Error.class)))
    @ApiResponse(responseCode = "401", description = "Введён неверно номер или пароль", content = @Content(schema = @Schema(implementation = Error.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка сервера", content = @Content(schema = @Schema(implementation = Error.class)))
    public ResponseEntity<AuthResponse> register(
            @RequestBody RegisterRequest request
    ) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(description = "Аутентификация работника")
    @ApiResponse(responseCode = "200", description = "Авторизация пройдена", content = @Content(schema = @Schema(implementation = Error.class)))
    @ApiResponse(responseCode = "401", description = "Введен неверно номер или пароль", content = @Content(schema = @Schema(implementation = Error.class)))
    @ApiResponse(responseCode = "403", description = "Аккаунт пользователя заблокирован", content = @Content(schema = @Schema(implementation = Error.class)))
    @ApiResponse(responseCode = "500", description = "Ошибка сервера", content = @Content(schema = @Schema(implementation = Error.class)))
    public ResponseEntity<AuthResponse> login(
            @RequestBody AuthRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse
    ) {
        AuthResponse response = authService.login(request, servletRequest, servletResponse);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    @Operation(description = "Выход из аккаунта (уничтожение сессии)")
    @ApiResponse(responseCode = "200", description = "Успешный выход")
    @ApiResponse(responseCode = "500", description = "Ошибка сервера")
    public ResponseEntity<Void> logout(HttpServletRequest servletRequest) {
        authService.logout(servletRequest);
        return ResponseEntity.ok().build();
    }
}