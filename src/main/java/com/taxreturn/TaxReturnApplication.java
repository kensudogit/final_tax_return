package com.taxreturn;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 確定申告システムのメインアプリケーションクラス
 * 
 * このクラスは確定申告システムのエントリーポイントです。
 * Spring Bootアプリケーションとして起動し、スケジューリング機能を有効化します。
 * 
 * 主な機能：
 * - Spring Bootアプリケーションの起動
 * - スケジューリング機能の有効化（定期通知など）
 * - 自動設定の有効化
 * 
 * @author Tax Return System Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableScheduling
public class TaxReturnApplication {

    /**
     * アプリケーションのメインメソッド
     * 
     * @param args コマンドライン引数
     */
    public static void main(String[] args) {
        SpringApplication.run(TaxReturnApplication.class, args);
    }
} 