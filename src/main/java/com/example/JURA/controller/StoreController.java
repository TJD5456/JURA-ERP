package com.example.JURA.controller;

import com.example.JURA.entity.User;
import com.example.JURA.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/store") // 주소: http://localhost:8081/store
@RequiredArgsConstructor
public class StoreController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // 회원가입 신청
    @PostMapping
    public ResponseEntity<?> signup(@RequestBody User user) {

        // 1. 아이디 중복 체크
        if (userRepository.existsByOwnerId(user.getOwnerId())) {
            return ResponseEntity.badRequest().body("이미 존재하는 아이디입니다.");
        }

        // 2. 비밀번호 암호화 및 기본 정보 설정
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("STORE");       // 가맹점주 권한
        user.setApproved(false);     // 승인 대기 상태로 시작

        // 3. 저장
        userRepository.save(user);

        return ResponseEntity.ok("가입 신청 완료! 관리자 승인을 기다리세요.");
    }
}