package com.example.JURA.controller;

import com.example.JURA.entity.Product;
import com.example.JURA.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;

    // 1. 전체 상품 조회 (누구나 볼 수 있음)
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // 2. 상품 등록 (파일 업로드 버전!)
    @PostMapping
    public ResponseEntity<?> createProduct(
            @RequestPart("product") Product product,
            @RequestPart(value = "image", required = false) MultipartFile file
    ) {
        // 1. 이미지 파일이 들어왔다면 저장하기
        if (file != null && !file.isEmpty()) {
            try {
                // 저장할 경로 (아까 설정한 그 폴더!)
                String uploadDir = "C:/jura/uploads/";

                // 파일 이름이 겹치지 않게 UUID 사용 (예: baseball.jpg -> 1234-abcd-baseball.jpg)
                String originalFileName = file.getOriginalFilename();
                String fileName = UUID.randomUUID().toString() + "_" + originalFileName;

                // 실제 파일 저장 (내 컴퓨터로 전송)
                File dest = new File(uploadDir + fileName);
                file.transferTo(dest);

                // DB에는 "접속할 수 있는 주소"를 저장
                product.setImageUrl("http://localhost:8081/images/" + fileName);

            } catch (IOException e) {
                e.printStackTrace();
                return ResponseEntity.internalServerError().body("이미지 저장 실패 ㅠㅠ");
            }
        } else {
            // 이미지를 안 올렸으면 기본 이미지 사용
            product.setImageUrl("https://cdn-icons-png.flaticon.com/512/1099/1099672.png");
        }

        // 2. 나머지 정보 DB 저장
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.ok(savedProduct);
    }

    // 3. 상품 수정 (가격이나 재고 변경)
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("상품을 찾을 수 없습니다."));

        product.setName(productDetails.getName());
        product.setPrice(productDetails.getPrice());
        product.setStock(productDetails.getStock());

        final Product updatedProduct = productRepository.save(product);
        return ResponseEntity.ok(updatedProduct);
    }

    // 4. 상품 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("상품을 찾을 수 없습니다."));

        productRepository.delete(product);
        return ResponseEntity.ok("상품 삭제 완료");
    }
}