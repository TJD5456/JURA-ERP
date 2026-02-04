package com.example.JURA.repository;

import com.example.JURA.entity.Store;
import com.example.JURA.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreRepository extends JpaRepository<Store, Long> {
    // ★ 이 한 줄이 없어서 빨간 줄이 떴던 겁니다!
    Store findByOwner(User owner);
}