package com.taxreturn.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 確定申告書エンティティクラス
 * 
 * 確定申告書の情報を管理するエンティティです。
 * 申告書の基本情報、収入・控除情報、税額計算結果を保持します。
 * 
 * 主な機能：
 * - 確定申告書の基本情報管理
 * - 収入・控除情報の管理
 * - 税額計算結果の管理
 * - 申告書のステータス管理
 * - 関連エンティティとの関連付け
 * 
 * @author Tax Return System Team
 * @version 1.0.0
 */
@Entity
@Table(name = "tax_returns")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaxReturn {
    
    /** 確定申告書ID（主キー） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** ユーザー（多対1） */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    /** 申告年 */
    @Column(name = "tax_year", nullable = false)
    private Integer taxYear;
    
    /** 申告区分 */
    @Enumerated(EnumType.STRING)
    @Column(name = "filing_status", nullable = false, length = 20)
    private FilingStatus filingStatus;
    
    /** 収入合計 */
    @Column(name = "total_income", precision = 15, scale = 2)
    private BigDecimal totalIncome = BigDecimal.ZERO;
    
    /** 控除合計 */
    @Column(name = "total_deductions", precision = 15, scale = 2)
    private BigDecimal totalDeductions = BigDecimal.ZERO;
    
    /** 課税所得 */
    @Column(name = "taxable_income", precision = 15, scale = 2)
    private BigDecimal taxableIncome = BigDecimal.ZERO;
    
    /** 税額 */
    @Column(name = "tax_amount", precision = 15, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    /** 還付額 */
    @Column(name = "refund_amount", precision = 15, scale = 2)
    private BigDecimal refundAmount = BigDecimal.ZERO;
    
    /** 申告書ステータス */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TaxReturnStatus status = TaxReturnStatus.DRAFT;
    
    /** 提出日時 */
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
    
    /** 承認日時 */
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    /** 承認者 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;
    
    /** 作成日時 */
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    /** 更新日時 */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /** 収入リスト（1対多） */
    @OneToMany(mappedBy = "taxReturn", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Income> incomes;
    
    /** 控除リスト（1対多） */
    @OneToMany(mappedBy = "taxReturn", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Deduction> deductions;
    
    /** 扶養家族リスト（1対多） */
    @OneToMany(mappedBy = "taxReturn", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Dependent> dependents;
    
    /** 添付書類リスト（1対多） */
    @OneToMany(mappedBy = "taxReturn", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Attachment> attachments;
    
    /** 申告履歴リスト（1対多） */
    @OneToMany(mappedBy = "taxReturn", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TaxReturnHistory> history;
    
    /**
     * 申告区分の列挙型
     */
    public enum FilingStatus {
        /** 単身 */
        SINGLE, 
        /** 配偶者有り */
        MARRIED, 
        /** 世帯主 */
        HEAD_OF_HOUSEHOLD
    }
    
    /**
     * 申告書ステータスの列挙型
     */
    public enum TaxReturnStatus {
        /** 下書き */
        DRAFT, 
        /** 提出済み */
        SUBMITTED, 
        /** 承認済み */
        APPROVED, 
        /** 却下 */
        REJECTED
    }
    
    /**
     * 課税所得を計算する
     * 収入合計から控除合計を引いて課税所得を算出します。
     */
    public void calculateTaxableIncome() {
        this.taxableIncome = this.totalIncome.subtract(this.totalDeductions);
        if (this.taxableIncome.compareTo(BigDecimal.ZERO) < 0) {
            this.taxableIncome = BigDecimal.ZERO;
        }
    }
    
    /**
     * 収入合計を計算する
     * 収入リストの金額を合計して収入合計を算出します。
     */
    public void calculateTotalIncome() {
        this.totalIncome = this.incomes.stream()
                .map(Income::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * 控除合計を計算する
     * 控除リストの金額を合計して控除合計を算出します。
     */
    public void calculateTotalDeductions() {
        this.totalDeductions = this.deductions.stream()
                .map(Deduction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
} 