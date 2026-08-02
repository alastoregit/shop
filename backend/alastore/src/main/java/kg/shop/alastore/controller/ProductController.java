package kg.shop.alastore.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kg.shop.alastore.request.ProductRequest;
import kg.shop.alastore.response.ProductResponse;
import kg.shop.alastore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping(path = "api/v1/products", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "products", description = "REST API для товаров")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(description = "Получить все товары (с фильтрами)")
    public ResponseEntity<Page<ProductResponse>> getAll(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(productService.getAll(category, gender, search, pageable));
    }

    @GetMapping("/{id}")
    @Operation(description = "Получить товар по id")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(description = "Создать товар (только администратор)")
    public ResponseEntity<ProductResponse> create(
            @RequestPart("data")                          String          dataJson,
            @RequestPart(value = "images", required = false) List<MultipartFile> images
    ) throws Exception {
        ProductRequest req = new com.fasterxml.jackson.databind.ObjectMapper()
                .readValue(dataJson, ProductRequest.class);
        return ResponseEntity.ok(productService.create(req, images));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(description = "Обновить товар (только администратор)")
    public ResponseEntity<ProductResponse> update(
            @PathVariable Long id,
            @RequestPart("data")                             String          dataJson,
            @RequestPart(value = "images", required = false) List<MultipartFile> images
    ) throws Exception {
        ProductRequest req = new com.fasterxml.jackson.databind.ObjectMapper()
                .readValue(dataJson, ProductRequest.class);
        return ResponseEntity.ok(productService.update(id, req, images));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(description = "Удалить товар (только администратор)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}