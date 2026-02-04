package com.example.JURA.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
public class StockHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ★ 이 친구가 꼭 있어야 합니다!
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private int quantityChanged; // 변동 수량 (+10, -5 등)
    private String reason;       // 사유 (입고, 주문출고 등)
    private LocalDateTime recordedAt; // 기록 시간
}