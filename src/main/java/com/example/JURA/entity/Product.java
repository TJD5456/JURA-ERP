package com.example.JURA.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter
@NoArgsConstructor // 기본 생성자 (JPA 필수)
@AllArgsConstructor // 모든 필드를 넣는 생성자 (테스트용)
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;        // 상품명 (예: A2000 글러브)
    private String brand;       // 브랜드 (예: 윌슨, 미즈노)
    private String category;    // 카테고리 (예: 글러브, 배트)
    private String position;    // 포지션 (예: 투수, 내야수)
    private String type;        // 등급 (예: 프로용, 엘리트용)

    private int price;          // 판매가 (소비자가)
    private int supplyPrice;    // 공급가 (원가)
    private int stock;          // 재고

    private String status;      // 상태 (예: 판매중, 품절)
    private String description; // 상세 설명
    private String imageUrl;    // 이미지 경로
}