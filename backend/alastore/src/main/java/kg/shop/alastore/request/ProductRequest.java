package kg.shop.alastore.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ProductRequest {
    private String name;
    private String article;
    private String description;
    private long salePrice;
    private Long oldPrice;
    private String category;
    private String gender;
    private String badge;
    private String material;
    private List<String> sizes;
}