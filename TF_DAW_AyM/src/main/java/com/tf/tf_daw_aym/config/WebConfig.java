package com.tf.tf_daw_aym.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Configurar el servido de archivos estáticos para imágenes de productos
        Path productosPath = Paths.get("src/main/resources/static/images/productos");
        String productosDir = productosPath.toFile().getAbsolutePath();

        registry.addResourceHandler("/images/productos/**")
                .addResourceLocations("file:" + productosDir + "/");

        Path kitsPath = Paths.get("src/main/resources/static/images/kits");
        String kitsDir = kitsPath.toFile().getAbsolutePath();
        registry.addResourceHandler("/images/kits/**")
                .addResourceLocations("file:" + kitsDir + "/");
    }
}
