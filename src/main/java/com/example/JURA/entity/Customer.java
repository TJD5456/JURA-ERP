package com.example.JURA.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
public class Customer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String phone;
    private String note;
    private LocalDateTime joinDate;

    @ManyToOne
    @JoinColumn(name = "store_id")
    private Store store;      // 소속 매장
}