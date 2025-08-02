package com.taxreturn.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 通知エンティティクラス
 * 
 * システムからの通知情報を管理するエンティティです。
 * ユーザーへの各種通知、アラート、メッセージを保持します。
 * 
 * 主な機能：
 * - 通知の基本情報管理
 * - 通知タイプの管理
 * - 既読・未読状態の管理
 * - ユーザーとの関連付け
 * 
 * @author Tax Return System Team
 * @version 1.0.0
 */
@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    
    /** 通知ID（主キー） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** ユーザー（多対1） */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    /** 通知タイトル */
    @Column(nullable = false, length = 100)
    private String title;
    
    /** 通知メッセージ */
    @Column(nullable = false)
    private String message;
    
    /** 通知タイプ */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationType type;
    
    /** 既読フラグ */
    @Column(name = "is_read")
    private Boolean isRead = false;
    
    /** 作成日時 */
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    /**
     * 通知タイプの列挙型
     */
    public enum NotificationType {
        /** 情報 */
        INFO("情報"),
        /** 警告 */
        WARNING("警告"),
        /** エラー */
        ERROR("エラー"),
        /** 成功 */
        SUCCESS("成功");
        
        /** 表示名 */
        private final String displayName;
        
        /**
         * コンストラクタ
         * 
         * @param displayName 表示名
         */
        NotificationType(String displayName) {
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