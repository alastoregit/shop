package kg.shop.alastore.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AuthRequest {
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Неверный формат номера телефона. Используйте от 10 до 15 цифр")
    @Schema(description = "Телефон", requiredMode = Schema.RequiredMode.REQUIRED)
    private String phone;
    @NotBlank(message = "Пароль не должен быть пустым")
    @Schema(description = "Пароль", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
}