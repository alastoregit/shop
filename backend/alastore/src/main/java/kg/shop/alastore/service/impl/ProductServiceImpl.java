package kg.shop.alastore.service.impl;

import kg.shop.alastore.entity.ProductEntity;
import kg.shop.alastore.repository.ProductRepository;
import kg.shop.alastore.request.ProductRequest;
import kg.shop.alastore.response.ProductResponse;
import kg.shop.alastore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    //    private static final String UPLOAD_DIR = "uploads/products/";
    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    private Path productsDir() {
        return Paths.get(uploadDir, "products");
    }


    @Transactional(readOnly = true)
    public Page<ProductResponse> getAll(String category, String gender, String search, Pageable pageable) {
        String cat = (category != null && !category.isBlank()) ? category : null;
        String gen = (gender   != null && !gender.isBlank())   ? gender   : null;
        String q   = (search   != null && !search.isBlank())   ? search   : null;

        return productRepository.findFiltered(cat, gen, q, pageable)
                .map(this::toResponse);
    }
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public ProductResponse create(ProductRequest req, List<MultipartFile> images) {
        List<String> imageUrls = saveImages(images);

        return saveProductInTransaction(new ProductEntity(), req, imageUrls);
    }

    @Transactional
    protected ProductResponse saveProductInTransaction(ProductEntity p, ProductRequest req, List<String> imageUrls) {
        if (p.getUuid() == null) {
            p.setUuid(UUID.randomUUID().toString());
        }
        fillFromRequest(p, req);
        p.setImageUrls(imageUrls);
        return toResponse(productRepository.save(p));
    }

    public ProductResponse update(Long id, ProductRequest req, List<MultipartFile> images) {
        ProductEntity p = findOrThrow(id);
        List<String> newUrls;

        if (images != null && !images.isEmpty() && !images.get(0).isEmpty()) {
            newUrls = saveImages(images);
            deleteOldImages(p.getImageUrls());
        } else {
            newUrls = p.getImageUrls();
        }

        return saveProductInTransaction(p, req, newUrls);
    }

    @Transactional
    public void delete(Long id) {
        ProductEntity p = findOrThrow(id);
        p.setDeletedAt(java.sql.Timestamp.from(java.time.Instant.now()));
        productRepository.save(p);
    }

    private ProductEntity findOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден: " + id));
    }

    private void fillFromRequest(ProductEntity p, ProductRequest req) {
        p.setName(req.getName());
        p.setArticle(req.getArticle());
        p.setDescription(req.getDescription());
        p.setSalePrice(req.getSalePrice());
        p.setOldPrice(req.getOldPrice());
        p.setCategory(req.getCategory());
        p.setGender(req.getGender() != null ? req.getGender() : "unisex");
        p.setBadge(req.getBadge());
        p.setMaterial(req.getMaterial());
        p.setSizes(req.getSizes() != null ? req.getSizes() : List.of());
    }

    private List<String> saveImages(List<MultipartFile> images) {
        if (images == null || images.isEmpty()) return List.of();
        List<String> urls = new ArrayList<>();
        try {
//            Path dir = Paths.get(UPLOAD_DIR);
            Path dir = productsDir();
            Files.createDirectories(dir);
            for (MultipartFile file : images) {
                if (file.isEmpty()) continue;
                String ext      = getExtension(file.getOriginalFilename());
                String filename = UUID.randomUUID() + ext;
                Files.copy(file.getInputStream(),
                        dir.resolve(filename),
                        StandardCopyOption.REPLACE_EXISTING);
                urls.add("/uploads/products/" + filename);
            }
        } catch (IOException e) {
            throw new RuntimeException("Ошибка сохранения фото: " + e.getMessage(), e);
        }
        return urls;
    }

    //    private void deleteOldImages(List<String> oldUrls) {
//        if (oldUrls == null || oldUrls.isEmpty()) return;
//        for (String url : oldUrls) {
//            try {
//                String relativePath = url.startsWith("/") ? url.substring(1) : url;
//                Path path = Paths.get(relativePath);
//                Files.deleteIfExists(path);
//            } catch (IOException e) {
//                System.err.println("Не удалось удалить старый файл изображения: " + url + " | " + e.getMessage());
//            }
//        }
//    }
    private void deleteOldImages(List<String> oldUrls) {
        if (oldUrls == null || oldUrls.isEmpty()) return;
        for (String url : oldUrls) {
            try {
                // url вида "/uploads/products/xxx.jpg" -> берём только имя файла
                String filename = url.substring(url.lastIndexOf('/') + 1);
                Path path = productsDir().resolve(filename);
                Files.deleteIfExists(path);
            } catch (IOException e) {
                System.err.println("Не удалось удалить старый файл изображения: " + url + " | " + e.getMessage());
            }
        }
    }

    private String getExtension(String filename) {
        if (filename == null) return ".jpg";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot).toLowerCase() : ".jpg";
    }

    private ProductResponse toResponse(ProductEntity p) {
        List<String> urls = p.getImageUrls() != null ? p.getImageUrls() : List.of();
        return ProductResponse.builder()
                .id(p.getId())
                .uuid(p.getUuid())
                .article(p.getArticle())
                .name(p.getName())
                .description(p.getDescription())
                .salePrice(p.getSalePrice())
                .oldPrice(p.getOldPrice())
                .category(p.getCategory())
                .gender(p.getGender())
                .badge(p.getBadge())
                .material(p.getMaterial())
                .sizes(p.getSizes() != null ? p.getSizes() : List.of())
                .imageUrls(urls)
                .image(urls.isEmpty() ? null : urls.getFirst())
                .build();
    }
}