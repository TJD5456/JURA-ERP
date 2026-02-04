package com.example.JURA.controller;

import com.example.JURA.entity.Store; // ★ 추가
import com.example.JURA.entity.User;
import com.example.JURA.repository.StoreRepository; // ★ 추가
import com.example.JURA.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional; // ★ 추가
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository; // ★ 추가: 매장 저장을 위해 필요!
    private final PasswordEncoder passwordEncoder;

    // 1. 로그인
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginUser) {
        User user = userRepository.findByOwnerId(loginUser.getOwnerId())
                .orElse(null);

        if (user == null || !passwordEncoder.matches(loginUser.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body("아이디 또는 비밀번호가 일치하지 않습니다.");
        }

        if (user.getRole().equals("STORE") && !user.isApproved()) {
            return ResponseEntity.status(403).body("아직 가입 승인 대기 중입니다. 관리자에게 문의하세요.");
        }

        return ResponseEntity.ok(user);
    }

    // 2. 아이디 중복 체크
    @GetMapping("/check-id")
    public ResponseEntity<?> checkId(@RequestParam String ownerId) {
        boolean exists = userRepository.existsByOwnerId(ownerId);
        return ResponseEntity.ok(Collections.singletonMap("exists", exists));
    }

    // 3. 승인 대기 중인 유저 목록 가져오기
    @GetMapping("/pending")
    public ResponseEntity<?> getPendingUsers() {
        return ResponseEntity.ok(userRepository.findByIsApproved(false));
    }

    // 4. ★ [핵심 수정] 승인 처리하기 (버튼 누르면 매장도 같이 생성!)
    @PostMapping("/approve")
    @Transactional // DB 안전 장치
    public ResponseEntity<?> approveUser(@RequestParam String ownerId) {
        User user = userRepository.findByOwnerId(ownerId).orElse(null);
        if (user != null) {
            // 1) 유저 승인 상태 변경
            user.setApproved(true);
            userRepository.save(user);

            // 2) ★ 매장(Store) 자동 생성 로직 추가 ★
            // 이미 매장이 있는지 확인 (중복 생성 방지)
            if (storeRepository.findByOwner(user) == null) {
                Store store = new Store();
                store.setStoreName(user.getStoreName()); // 가입 때 적은 매장명
                store.setOwner(user);                    // 점주 연결
                store.setPhone(user.getPhone());         // 전화번호 연결
                store.setAddress("주소 미입력");           // 기본값 (나중에 수정 가능)

                storeRepository.save(store); // DB에 쾅! 저장
                System.out.println("✅ 매장 자동 생성 완료: " + store.getStoreName());
            }

            return ResponseEntity.ok("승인 및 매장 생성 완료");
        }
        return ResponseEntity.badRequest().body("유저를 찾을 수 없습니다.");
    }

    // 5. 회원가입
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody User user) {
        if (userRepository.existsByOwnerId(user.getOwnerId())) {
            return ResponseEntity.badRequest().body("이미 존재하는 아이디입니다.");
        }

        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        user.setRole("STORE");
        user.setApproved(false);

        userRepository.save(user);

        return ResponseEntity.ok("가입 신청이 완료되었습니다.");
    }

    // 6. 승인 완료된 정식 점주님 목록 조회
    @GetMapping
    public ResponseEntity<?> getAllApprovedOwners() {
        return ResponseEntity.ok(userRepository.findAll().stream()
                .filter(u -> "STORE".equals(u.getRole()) && u.isApproved())
                .toList());
    }

    // 7. 점주 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return ResponseEntity.ok("사용자가 삭제되었습니다.");
    }

    // 8. 비밀번호 초기화
    @PutMapping("/{id}/reset-password")
    public ResponseEntity<?> resetPassword(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("유저 없음"));
        user.setPassword(passwordEncoder.encode("1234"));
        userRepository.save(user);
        return ResponseEntity.ok("비밀번호가 '1234'로 초기화되었습니다.");
    }

    // 9. 내 정보 수정
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("유저 없음"));
        if (userDetails.getStoreName() != null) user.setStoreName(userDetails.getStoreName());
        if (userDetails.getPhone() != null) user.setPhone(userDetails.getPhone());
        if (userDetails.getPassword() != null && !userDetails.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
        }
        userRepository.save(user);
        return ResponseEntity.ok("정보가 수정되었습니다.");
    }
}