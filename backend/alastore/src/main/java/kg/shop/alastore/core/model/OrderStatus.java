package kg.shop.alastore.core.model;


import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true, description = """
    CREATED - Заказ создан

    PAID - Заказ оплачен

    CANCELED - Заказ отменен
    
    COMPLETED - Заказ завершен
    """)
public enum OrderStatus {
    CREATED,
    PAID,
    CANCELED,
    COMPLETED
}