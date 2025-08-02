package com.taxreturn.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 扶養家族エンティティクラス
 * 
 * 確定申告書の扶養家族情報を管理するエンティティです。
 * 扶養家族の基本情報、続柄、特別条件を保持します。
 * 
 * 主な機能：
 * - 扶養家族の基本情報管理
 * - 続柄の管理
 * - 特別条件の管理（学生、障害者等）
 * - 確定申告書との関連付け
 * 
 * @author Tax Return System Team
 * @version 1.0.0
 */
@Entity
@Table(name = "dependents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Dependent {
    
    /** 扶養家族ID（主キー） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** 確定申告書（多対1） */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_return_id", nullable = false)
    private TaxReturn taxReturn;
    
    /** 名 */
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;
    
    /** 姓 */
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;
    
    /** 続柄 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Relationship relationship;
    
    /** 生年月日 */
    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;
    
    /** 学生フラグ */
    @Column(name = "is_student")
    private Boolean isStudent = false;
    
    /** 障害者フラグ */
    @Column(name = "is_disabled")
    private Boolean isDisabled = false;
    
    /** 作成日時 */
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    /**
     * 続柄の列挙型
     */
    public enum Relationship {
        /** 配偶者 */
        SPOUSE("配偶者"),
        /** 子 */
        CHILD("子"),
        /** 親 */
        PARENT("親"),
        /** 祖父母 */
        GRANDPARENT("祖父母"),
        /** 兄弟姉妹 */
        SIBLING("兄弟姉妹"),
        /** その他 */
        OTHER("その他");
        
        /** 表示名 */
        private final String displayName;
        
        /**
         * コンストラクタ
         * 
         * @param displayName 表示名
         */
        Relationship(String displayName) {
            this.displayName = displayName;
        }
        
        /**
         * 表示名を取得する
         * 
         * @return 表示名
         */
        public String getDisplayName() {
            return displayName;
        }
    }
    
    /**
     * フルネームを取得する
     * 
     * @return 姓 + 名の形式のフルネーム
     */
    public String getFullName() {
        return lastName + " " + firstName;
    }
    
    /**
     * 年齢を計算する
     * 
     * @return 現在の年齢
     */
    public int getAge() {
        return LocalDate.now().getYear() - birthDate.getYear();
    }
} 