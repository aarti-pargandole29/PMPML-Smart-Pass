package com.pmpml.pmpml_smartpass;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class FrontendResourceConfig implements WebMvcConfigurer {

    private final Path frontendRoot;

    public FrontendResourceConfig(
            @Value("${smartpass.frontend-root:../}") String frontendRoot) {
        this.frontendRoot = Path.of(frontendRoot)
                .toAbsolutePath()
                .normalize();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/*.html")
                .addResourceLocations(
    frontendRoot.toUri().toString(),
    "classpath:/static/"
);
        registry.addResourceHandler("/css/**")
                .addResourceLocations(frontendRoot.resolve("css").toUri().toString());
        registry.addResourceHandler("/image/**")
                .addResourceLocations(frontendRoot.resolve("image").toUri().toString());
    }
}
