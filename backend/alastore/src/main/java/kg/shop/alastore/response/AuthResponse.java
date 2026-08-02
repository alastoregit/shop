package kg.shop.alastore.response;

import io.swagger.v3.oas.annotations.media.Schema;
import kg.shop.alastore.enums.RoleStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AuthResponse {
    @Schema(description = "Уникальный идентификатор", requiredMode = Schema.RequiredMode.REQUIRED)
    private long id;
    @Schema(description = "Имя", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String firstName;
    @Schema(description = "Фамилия", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String lastName;
    @Schema(description = "Номер телефона", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String phone;
    @Schema(description = "Адрес электронной почты", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;
    @Schema(description = "Роль пользователя", requiredMode = Schema.RequiredMode.REQUIRED)
    private RoleStatus role;
}