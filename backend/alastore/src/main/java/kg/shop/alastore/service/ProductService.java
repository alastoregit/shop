package kg.shop.alastore.service;


import kg.shop.alastore.request.ProductRequest;
import kg.shop.alastore.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductService {
    Page<ProductResponse> getAll(String category, String search, String gender, Pageable pageable);
    ProductResponse getById(Long id);
    ProductResponse create(ProductRequest req, List<MultipartFile> images);
    ProductResponse update(Long id, ProductRequest req, List<MultipartFile> images);
    void delete(Long id);
}