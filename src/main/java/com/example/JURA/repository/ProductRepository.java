package com.example.JURA.repository;

import com.example.JURA.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    // 텅 비어 있어도 정상!
}
