package com.taxreturn.repository;

import com.taxreturn.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    // アクティブユーザーを検索するメソッド
    List<User> findByIsActive(Boolean isActive);
} 