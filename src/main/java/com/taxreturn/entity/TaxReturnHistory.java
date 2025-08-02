package com.taxreturn.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 申告履歴エンティティクラス
 * 
 * 確定申告書の操作履歴を管理するエンティティです。
 * 申告書に対する各種操作の記録を保持します。
 * 
 * 主な機能：
 * - 操作履歴の記録
 * - 操作者の管理
 * - 操作タイプの管理
 * - 確定申告書との関連付け
 * 
 * @author Tax Return System Team
 * @version 1.0.0
 */
@Entity
@Table(name = "tax_return_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaxReturnHistory {
    
    /** 履歴ID（主キー） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** 確定申告書（多対1） */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_return_id", nullable = false)
    private TaxReturn taxReturn;
    
    /** 操作タイプ */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Action action;
    
    /** 操作者 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by")
    private User performedBy;
    
    /** 操作説明 */
    @Column
    private String description;
    
    /** 操作日時 */
    @CreationTimestamp
    @Column(name = "performed_at")
    private LocalDateTime performedAt;
    
    /**
     * 操作タイプの列挙型
     */
    public enum Action {
        /** 作成 */
        CREATED("作成"),
        /** 更新 */
        UPDATED("更新"),
        /** 提出 */
        SUBMITTED("提出"),
        /** 承認 */
        APPROVED("承認"),
        /** 却下 */
        REJECTED("却下"),
        /** ダウンロード */
        DOWNLOADED("ダウンロード"),
        /** 印刷 */
        PRINTED("印刷");
        
        /** 表示名 */
        private final String displayName;
        
        /**
         * コンストラクタ
         * 
         * @param displayName 表示名
         */
        Action(String displayName) {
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