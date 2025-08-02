package com.taxreturn.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 控除エンティティクラス
 * 
 * 確定申告書の控除情報を管理するエンティティです。
 * 各種控除の種類、金額、証明書情報を保持します。
 * 
 * 主な機能：
 * - 控除の種類管理（基礎控除、配偶者控除等）
 * - 控除金額の管理
 * - 証明書情報の管理
 * - 確定申告書との関連付け
 * 
 * @author Tax Return System Team
 * @version 1.0.0
 */
@Entity
@Table(name = "deductions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Deduction {
    
    /** 控除ID（主キー） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** 確定申告書（多対1） */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_return_id", nullable = false)
    private TaxReturn taxReturn;
    
    /** 控除の種類 */
    @Enumerated(EnumType.STRING)
    @Column(name = "deduction_type", nullable = false, length = 50)
    private DeductionType deductionType;
    
    /** 控除金額 */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    
    /** 説明 */
    @Column
    private String description;
    
    /** 証明書ファイルパス */
    @Column(name = "document_path", length = 255)
    private String documentPath;
    
    /** 作成日時 */
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    /**
     * 控除の種類の列挙型
     * 所得税法で定められた各種控除を定義
     */
    public enum DeductionType {
        /** 基礎控除（48万円） */
        BASIC_DEDUCTION("基礎控除", 480000),
        /** 配偶者控除（38万円） */
        SPOUSE_DEDUCTION("配偶者控除", 380000),
        /** 扶養控除（38万円） */
        DEPENDENT_DEDUCTION("扶養控除", 380000),
        /** 医療費控除（実費） */
        MEDICAL_EXPENSE("医療費控除", 0),
        /** 社会保険料控除（実費） */
        SOCIAL_INSURANCE("社会保険料控除", 0),
        /** 生命保険料控除（1.2万円） */
        LIFE_INSURANCE("生命保険料控除", 12000),
        /** 地震保険料控除（5万円） */
        EARTHQUAKE_INSURANCE("地震保険料控除", 50000),
        /** 寄附金控除（実費） */
        DONATION("寄附金控除", 0),
        /** 障害者控除（27万円） */
        DISABILITY_DEDUCTION("障害者控除", 270000),
        /** 寡婦控除（27万円） */
        WIDOW_DEDUCTION("寡婦控除", 270000),
        /** 勤労学生控除（27万円） */
        WORKING_STUDENT_DEDUCTION("勤労学生控除", 270000);
        
        /** 表示名 */
        private final String displayName;
        /** デフォルト控除額 */
        private final int defaultAmount;
        
        /**
         * コンストラクタ
         * 
         * @param displayName 表示名
         * @param defaultAmount デフォルト控除額
         */
        DeductionType(String displayName, int defaultAmount) {
            this.displayName = displayName;
            this.defaultAmount = defaultAmount;
        }
        
        /**
         * 表示名を取得する
         * 
         * @return 表示名
         */
        public String getDisplayName() {
            return displayName;
        }
        
        /**
         * デフォルト控除額を取得する
         * 
         * @return デフォルト控除額
         */
        public int getDefaultAmount() {
            return defaultAmount;
        }
    }
} 