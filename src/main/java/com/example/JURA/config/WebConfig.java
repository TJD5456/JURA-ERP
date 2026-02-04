package com.example.JURA.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 모든 주소에 대해서
                .allowedOrigins("http://localhost:5173") // 리액트 서버 주소 허용
                .allowedMethods("GET", "POST", "PUT", "DELETE") // 모든 요청 방식 허용
                .allowCredentials(true); // 쿠키나 인증 정보 허용
    }
}
