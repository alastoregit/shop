package kg.shop.alastore.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@Builder
@ToString
public class CartItemResponse {
    @Schema(description = "Id товара", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;
    @Schema(description = "uuid товара", requiredMode = Schema.RequiredMode.REQUIRED)
    private String productUuid;
    @Schema(description = "Название товара", requiredMode = Schema.RequiredMode.REQUIRED)
    private String productName;
    @Schema(description = "Первая картинка товара")
    private String imageUrl;
    @Schema(description = "Размер товара")
    private String size;
    @Schema(description = "Цена на момент добавления товара", requiredMode = Schema.RequiredMode.REQUIRED)
    private long priceSnapshot;
    @Schema(description = "Актуальная цена товара")
    private long currentPrice;
    @Schema(description = "Количество товара", requiredMode = Schema.RequiredMode.REQUIRED)
    private int quantity;
    @Schema(description = "Сумма", requiredMode = Schema.RequiredMode.REQUIRED)
    private long subtotal;
}