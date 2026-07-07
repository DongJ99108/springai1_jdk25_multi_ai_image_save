package com.example.springai1.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // 프로젝트 실행 위치의 uploads 폴더를 브라우저에서 /uploads/** 로 접근할 수 있게 연결합니다.
    // 예: uploads/generated-20260706_153000-a1b2c3d4.png
    // 브라우저 URL: http://localhost:8080/uploads/generated-20260706_153000-a1b2c3d4.png
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = Paths.get("uploads")
                .toAbsolutePath()
                .normalize();

        String uploadLocation = uploadPath.toUri().toString();

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadLocation);
    }
}
