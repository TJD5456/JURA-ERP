package com.example.JURA.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter             // 수정 가능
@NoArgsConstructor  // 빈 생성자
@AllArgsConstructor // 전체 생성자
@Builder
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String ownerId;   // 아이디

    @Column(nullable = false)
    private String password;  // 비밀번호

    @Column(nullable = false)
    private String ownerName; // 점주 이름

    @Column(nullable = false)
    private String storeName; // 가게 이름

    private String phone;     // 전화번호
    private String address;   // 주소

    private String role;      // 권한 (ADMIN, STORE)

    private boolean isApproved; // 승인 여부
}