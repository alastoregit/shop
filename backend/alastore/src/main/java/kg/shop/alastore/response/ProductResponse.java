package kg.shop.alastore.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ProductResponse {
    private Long id;
    private String uuid;
    private String article;
    private String name;
    private String description;
    private long salePrice;
    private Long oldPrice;
    private String category;
    private String gender;
    private String badge;
    private String material;
    private List<String> sizes;
    private List<String> imageUrls;
    private String image;
}