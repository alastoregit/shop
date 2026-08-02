package kg.shop.alastore.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class CartResponse {
    @Schema(description = "Id товара", requiredMode = Schema.RequiredMode.REQUIRED)
    public Long cartId;
    @Schema(description = "Список всех товаров в корзине", requiredMode = Schema.RequiredMode.REQUIRED)
    public List<CartItemResponse> items;
    @Schema(description = "Общее количество единиц товара", requiredMode = Schema.RequiredMode.REQUIRED)
    public int totalQuantity;
    @Schema(description = "Итоговая цена", requiredMode = Schema.RequiredMode.REQUIRED)
    public long totalPrice;
}