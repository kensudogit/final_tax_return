package com.taxreturn.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 収入エンティティクラス
 * 
 * 確定申告書の収入情報を管理するエンティティです。
 * 各種所得の種類、金額、源泉情報を保持します。
 * 
 * 主な機能：
 * - 収入の種類管理（給与、事業、不動産等）
 * - 収入金額の管理
 * - 源泉情報の管理
 * - 確定申告書との関連付け
 * 
 * @author Tax Return System Team
 * @version 1.0.0
 */
@Entity
@Table(name = "incomes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Income {
    
    /** 収入ID（主キー） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** 確定申告書（多対1） */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_return_id", nullable = false)
    private TaxReturn taxReturn;
    
    /** 所得の種類 */
    @Enumerated(EnumType.STRING)
    @Column(name = "income_type", nullable = false, length = 50)
    private IncomeType incomeType;
    
    /** 収入金額 */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    
    /** 説明 */
    @Column
    private String description;
    
    /** 源泉（支払者） */
    @Column(length = 100)
    private String source;
    
    /** 支払日 */
    @Column(name = "payment_date")
    private LocalDate paymentDate;
    
    /** 作成日時 */
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    /**
     * 所得の種類の列挙型
     * 所得税法で定められた10種類の所得を定義
     */
    public enum IncomeType {
        /** 給与所得 */
        SALARY("給与所得"),
        /** 事業所得 */
        BUSINESS("事業所得"),
        /** 不動産所得 */
        RENTAL("不動産所得"),
        /** 利子所得 */
        INTEREST("利子所得"),
        /** 配当所得 */
        DIVIDEND("配当所得"),
        /** 譲渡所得 */
        CAPITAL_GAIN("譲渡所得"),
        /** 一時所得 */
        TEMPORARY("一時所得"),
        /** 雑所得 */
        MISCELLANEOUS("雑所得"),
        /** 退職所得 */
        RETIREMENT("退職所得"),
        /** 山林所得 */
        FORESTRY("山林所得");
        
        /** 表示名 */
        private final String displayName;
        
        /**
         * コンストラクタ
         * 
         * @param displayName 表示名
         */
        IncomeType(String displayName) {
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
} 