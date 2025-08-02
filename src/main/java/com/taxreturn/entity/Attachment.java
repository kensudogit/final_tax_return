package com.taxreturn.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 添付書類エンティティクラス
 * 
 * 確定申告書に添付される書類情報を管理するエンティティです。
 * ファイルの基本情報、パス、サイズ等を保持します。
 * 
 * 主な機能：
 * - ファイルの基本情報管理
 * - ファイルタイプの判定
 * - ファイル拡張子の取得
 * - 確定申告書との関連付け
 * 
 * @author Tax Return System Team
 * @version 1.0.0
 */
@Entity
@Table(name = "attachments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Attachment {
    
    /** 添付書類ID（主キー） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** 確定申告書（多対1） */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_return_id", nullable = false)
    private TaxReturn taxReturn;
    
    /** ファイル名 */
    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;
    
    /** ファイルパス */
    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;
    
    /** ファイルタイプ */
    @Column(name = "file_type", nullable = false, length = 50)
    private String fileType;
    
    /** ファイルサイズ（バイト） */
    @Column(name = "file_size", nullable = false)
    private Long fileSize;
    
    /** 説明 */
    @Column
    private String description;
    
    /** アップロード日時 */
    @CreationTimestamp
    @Column(name = "uploaded_at")
    private LocalDateTime uploadedAt;
    
    /**
     * ファイル拡張子を取得する
     * 
     * @return ファイル拡張子（例：pdf, jpg）
     */
    public String getFileExtension() {
        if (fileName != null && fileName.contains(".")) {
            return fileName.substring(fileName.lastIndexOf(".") + 1);
        }
        return "";
    }
    
    /**
     * 画像ファイルかどうかを判定する
     * 
     * @return 画像ファイルの場合true
     */
    public boolean isImage() {
        String extension = getFileExtension().toLowerCase();
        return extension.equals("jpg") || extension.equals("jpeg") || 
               extension.equals("png") || extension.equals("gif");
    }
    
    /**
     * PDFファイルかどうかを判定する
     * 
     * @return PDFファイルの場合true
     */
    public boolean isPdf() {
        return getFileExtension().toLowerCase().equals("pdf");
    }
} 