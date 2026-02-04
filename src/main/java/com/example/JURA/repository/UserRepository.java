package com.example.JURA.repository;

import com.example.JURA.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByOwnerId(String ownerId);
    boolean existsByOwnerId(String ownerId);

    // ★ [추가] 승인 여부(isApproved)로 유저 목록 찾기
    List<User> findByIsApproved(boolean isApproved);
}