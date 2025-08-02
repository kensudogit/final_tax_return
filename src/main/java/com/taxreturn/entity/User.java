package com.taxreturn.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ユーザーエンティティクラス
 * 
 * 確定申告システムのユーザー情報を管理するエンティティです。
 * ユーザーの基本情報、認証情報、権限情報を保持します。
 * 
 * 主な機能：
 * - ユーザー基本情報の管理
 * - 認証情報の管理
 * - 権限管理（一般ユーザー・管理者）
 * - 確定申告書との関連付け
 * - 通知との関連付け
 * 
 * @author Tax Return System Team
 * @version 1.0.0
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    /** ユーザーID（主キー） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** ユーザー名（一意） */
    @Column(unique = true, nullable = false, length = 50)
    private String username;
    
    /** メールアドレス（一意） */
    @Column(unique = true, nullable = false, length = 100)
    private String email;
    
    /** パスワードハッシュ */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    /** 名 */
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;
    
    /** 姓 */
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;
    
    /** 生年月日 */
    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;
    
    /** 住所 */
    @Column(nullable = false)
    private String address;
    
    /** 電話番号 */
    @Column(length = 20)
    private String phone;
    
    /** ユーザー権限 */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private UserRole role = UserRole.USER;
    
    /** アカウント有効フラグ */
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    /** 作成日時 */
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    /** 更新日時 */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /** 確定申告書リスト（1対多） */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TaxReturn> taxReturns;
    
    /** 通知リスト（1対多） */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Notification> notifications;
    
    /**
     * ユーザー権限の列挙型
     */
    public enum UserRole {
        /** 一般ユーザー */
        USER, 
        /** 管理者 */
        ADMIN
    }
    
    /**
     * フルネームを取得する
     * 
     * @return 姓 + 名の形式のフルネーム
     */
    public String getFullName() {
        return lastName + " " + firstName;
    }
} 