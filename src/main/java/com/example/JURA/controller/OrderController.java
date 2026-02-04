package com.example.JURA.controller;

import com.example.JURA.entity.Product;
import com.example.JURA.entity.ProductOrder;
import com.example.JURA.entity.Store;
import com.example.JURA.entity.User;
import com.example.JURA.repository.ProductOrderRepository;
import com.example.JURA.repository.ProductRepository;
import com.example.JURA.repository.StoreRepository;
import com.example.JURA.repository.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
// ★ 주의: 여기에 @RequestMapping(...)이 있다면 반드시 지우세요! 충돌 납니다.
@RequiredArgsConstructor
public class OrderController {

    private final ProductOrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;

    // 데이터 받는 가방 (DTO)
    @Data
    static class OrderForm {
        private Long productId;
        private int quantity;
        private String ownerId;
    }

    // ==========================================
    // 1. [점주] 상품 발주 넣기 (재고 차감)
    // ==========================================
    @PostMapping("/order")
    @Transactional
    public ResponseEntity<?> createOrder(@RequestBody OrderForm form) {
        // 1. 유저 & 매장 확인
        User user = userRepository.findByOwnerId(form.getOwnerId()).orElse(null);
        if (user == null) return ResponseEntity.badRequest().body("잘못된 사용자입니다.");

        Store store = storeRepository.findByOwner(user);
        if (store == null) return ResponseEntity.badRequest().body("운영 중인 가맹점이 없습니다.");

        // 2. 상품 확인
        Product product = productRepository.findById(form.getProductId()).orElse(null);
        if (product == null) return ResponseEntity.badRequest().body("상품을 찾을 수 없습니다.");

        // 3. 재고 확인 및 차감
        if (product.getStock() < form.getQuantity()) {
            return ResponseEntity.badRequest().body("재고가 부족합니다! (남은: " + product.getStock() + "개)");
        }
        product.setStock(product.getStock() - form.getQuantity());
        productRepository.save(product);

        // 4. 주문 생성
        ProductOrder order = new ProductOrder();
        order.setStore(store);
        order.setProduct(product);
        order.setQuantity(form.getQuantity());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("APPROVED"); // 기본 승인

        orderRepository.save(order);
        return ResponseEntity.ok("주문 성공!");
    }

    // ==========================================
    // 2. [관리자] 전체 발주 내역 조회 (아까 404 뜬 범인!)
    // ==========================================
    @GetMapping("/api/admin/orders")
    public ResponseEntity<?> getAllOrders() {
        // 최신순 정렬
        List<ProductOrder> orders = orderRepository.findAll(Sort.by(Sort.Direction.DESC, "orderDate"));
        return ResponseEntity.ok(orders);
    }

    // ==========================================
    // 3. [관리자] 주문 상태 변경 (취소 시 재고 복구)
    // ==========================================
    @PutMapping("/order/{orderId}/status")
    @Transactional
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {

        ProductOrder order = orderRepository.findById(orderId).orElse(null);
        if (order == null) return ResponseEntity.badRequest().body("주문을 찾을 수 없습니다.");

        // 취소 시 재고 복구 로직
        if ("CANCELED".equals(status)) {
            if (!"APPROVED".equals(order.getStatus())) {
                return ResponseEntity.badRequest().body("이미 배송이 시작되어 취소 불가!");
            }
            Product product = order.getProduct();
            if (product != null) {
                product.setStock(product.getStock() + order.getQuantity());
                productRepository.save(product);
            }
        }

        order.setStatus(status);
        orderRepository.save(order);
        return ResponseEntity.ok("상태 변경 완료");
    }
    // ==========================================
    // 4. [점주 전용] 내 가게 주문 내역 조회
    // ==========================================
    @GetMapping("/api/orders/my")
    public ResponseEntity<?> getMyOrders(@RequestParam String ownerId) {
        // 1. 점주 확인
        User user = userRepository.findByOwnerId(ownerId).orElse(null);
        if (user == null) return ResponseEntity.badRequest().body("유저 정보 없음");

        // 2. 가게 확인
        Store store = storeRepository.findByOwner(user);
        if (store == null) return ResponseEntity.badRequest().body("가게 정보 없음");

        // 3. 우리 가게 주문만 찾아서 주기
        List<ProductOrder> myOrders = orderRepository.findByStore(store);
        return ResponseEntity.ok(myOrders);
    }
}