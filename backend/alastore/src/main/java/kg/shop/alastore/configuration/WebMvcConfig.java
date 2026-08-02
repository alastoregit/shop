package kg.shop.alastore.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

//    @Override
//    public void addResourceHandlers(ResourceHandlerRegistry registry) {
//        registry
//                .addResourceHandler("/uploads/**")
//                .addResourceLocations("file:uploads/");
//    }

    // Внедряем тот же путь, что и в сервисе
    @Value("${app.upload-dir:/app/uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Гарантируем, что путь к папке заканчивается слэшем
        String location = uploadDir.endsWith("/") ? uploadDir : uploadDir + "/";

        // Если путь абсолютный (начинается с / или C:), file: отработает корректно
        registry
                .addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + location);
    }
}
