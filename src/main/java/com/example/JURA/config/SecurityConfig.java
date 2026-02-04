package com.example.JURA.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. CSRF 설정: H2 콘솔 접근을 위해 명시적으로 무시 설정 후 비활성화
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**")
                        .disable()
                )

                // 2. CORS 설정: 리액트 연결 허용
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // 3. 주소 권한 설정
                .authorizeHttpRequests(auth -> auth
                        // ★ H2 콘솔 주소(/h2-console/**)를 허용 목록에 추가했습니다!
                        .requestMatchers("/h2-console/**", "/", "/store", "/order", "/api/**").permitAll()
                        .anyRequest().permitAll() // 개발 중이라 모두 허용
                )

                // 4. ★ 중요: H2 콘솔은 'Frame'을 쓰는데, 시큐리티가 이걸 막아서 흰 화면이 뜰 수 있습니다.
                // 이걸 풀어줘야 H2 로그인 화면이 제대로 보입니다.
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }

    // 비밀번호 암호화 도구 등록
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 리액트(3000번, 5173번) 접속 허용 설정
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:3000", "http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}