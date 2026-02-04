package com.example.JURA.service;

import com.example.JURA.entity.User;
import com.example.JURA.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // 회원가입 (점주 생성)
    public User create(String ownerId, String ownerName, String password, String storeName, String phone, String address) {
        User user = User.builder()
                .ownerId(ownerId)
                .ownerName(ownerName)
                .password(passwordEncoder.encode(password)) // 비밀번호 암호화
                .storeName(storeName)
                .phone(phone)
                .address(address)
                .role("STORE")       // ★ 수정: Role.STORE 대신 "STORE" (글자) 사용
                .isApproved(false)   // 승인 대기
                .build();

        return userRepository.save(user);
    }
}