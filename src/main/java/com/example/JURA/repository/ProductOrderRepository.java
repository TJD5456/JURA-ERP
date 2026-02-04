package com.example.JURA.repository;

import com.example.JURA.entity.ProductOrder;
import com.example.JURA.entity.Store; // ★ Store import 필수!
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductOrderRepository extends JpaRepository<ProductOrder, Long> {
    // ★ [추가] 특정 매장의 주문 내역만 싹 긁어오는 기능
    List<ProductOrder> findByStore(Store store);
}