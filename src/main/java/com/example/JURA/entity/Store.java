package com.example.JURA.entity;

import jakarta.persistence.*;
import lombok.Data; // @Data가 있어야 set... 메소드가 자동 생성됩니다!

@Entity
@Data // ★ 이게 없으면 setter를 못 씁니다. 꼭 확인하세요!
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String storeName;

    // ★ 점주와 연결하는 핵심 고리 (이게 없었을 확률 99%)
    @OneToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    private String phone;
    private String address;

    // 만약 Lombok(@Data)을 안 쓴다면 getter/setter를 직접 만들어야 합니다.
    // 하지만 보통은 @Data를 쓰시니 이대로 복사하면 해결될 겁니다.
}