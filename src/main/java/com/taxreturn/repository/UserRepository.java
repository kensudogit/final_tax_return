package com.taxreturn.repository;

import com.taxreturn.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ユーザーリポジトリインターフェース
 * 
 * ユーザーエンティティのデータアクセスを管理するリポジトリです。
 * Spring Data JPAを使用して基本的なCRUD操作とカスタムクエリを提供します。
 * 
 * 主な機能：
 * - ユーザーの基本CRUD操作
 * - ユーザー名・メールアドレスによる検索
 * - 権限による検索
 * - キーワード検索
 * - 統計情報の取得
 * 
 * @author Tax Return System Team
 * @version 1.0.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * ユーザー名でユーザーを検索する
     * 
     * @param username ユーザー名
     * @return ユーザー情報（存在しない場合は空）
     */
    Optional<User> findByUsername(String username);
    
    /**
     * メールアドレスでユーザーを検索する
     * 
     * @param email メールアドレス
     * @return ユーザー情報（存在しない場合は空）
     */
    Optional<User> findByEmail(String email);
    
    /**
     * ユーザー名の存在確認
     * 
     * @param username ユーザー名
     * @return 存在する場合true
     */
    boolean existsByUsername(String username);
    
    /**
     * メールアドレスの存在確認
     * 
     * @param email メールアドレス
     * @return 存在する場合true
     */
    boolean existsByEmail(String email);
    
    /**
     * 権限でユーザーを検索する
     * 
     * @param role ユーザー権限
     * @return 該当するユーザーリスト
     */
    List<User> findByRole(User.UserRole role);
    
    /**
     * アカウント有効フラグでユーザーを検索する
     * 
     * @param isActive アカウント有効フラグ
     * @return 該当するユーザーリスト
     */
    List<User> findByIsActive(Boolean isActive);
    
    /**
     * キーワードでユーザーを検索する
     * 名、姓、メールアドレスで部分一致検索を実行
     * 
     * @param keyword 検索キーワード
     * @return 該当するユーザーリスト
     */
    @Query("SELECT u FROM User u WHERE u.firstName LIKE %:keyword% OR u.lastName LIKE %:keyword% OR u.email LIKE %:keyword%")
    List<User> findByKeyword(@Param("keyword") String keyword);
    
    /**
     * 指定された権限のユーザー数を取得する
     * 
     * @param role ユーザー権限
     * @return ユーザー数
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(@Param("role") User.UserRole role);
} 