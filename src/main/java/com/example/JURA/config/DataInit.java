package com.example.JURA.config;

import com.example.JURA.entity.User;
import com.example.JURA.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInit {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner init() {
        return args -> {
            // "admin" 아이디가 없으면 관리자 계정 생성
            if (!userRepository.existsByOwnerId("admin")) {

                User admin = new User();
                admin.setOwnerId("admin");
                admin.setPassword(passwordEncoder.encode("admin"));
                admin.setOwnerName("관리자");
                admin.setStoreName("JURA 본사");
                admin.setRole("ADMIN");
                admin.setApproved(true); // 바로 승인

                // 빈 값 방지용 더미 데이터
                admin.setPhone("010-0000-0000");
                admin.setAddress("본사 사무실");

                userRepository.save(admin);
                System.out.println("✅ 관리자 계정 생성 완료 (ID: admin / PW: admin)");
            }
        };
    }
}