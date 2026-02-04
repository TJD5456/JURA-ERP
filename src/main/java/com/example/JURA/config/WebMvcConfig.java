package com.example.JURA.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // "http://localhost:8081/images/..." 로 접속하면
        // 내 컴퓨터 "C:/jura/uploads/" 폴더에 있는 파일을 보여준다!
        // (맥이나 리눅스라면 "file:/Users/사용자명/jura/uploads/" 처럼 경로를 맞춰주세요)
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:///C:/jura/uploads/");
    }
}