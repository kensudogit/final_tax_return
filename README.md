# 確定申告システム (Final Tax Return System)

## 概要
フルスペックの確定申告システムです。Spring Boot、AngularJS、PostgreSQLを使用したWebアプリケーションです。

## 技術スタック
- **バックエンド**: Spring Boot 3.x
- **フロントエンド**: AngularJS 1.8.x
- **データベース**: PostgreSQL 15
- **ビルドツール**: Gradle
- **コンテナ**: Docker & Docker Compose

## 機能
- ユーザー認証・認可
- 確定申告書作成・編集
- 収入・支出の入力・管理
- 控除項目の計算
- 税額計算
- 申告書のPDF出力
- 申告履歴管理
- 管理者機能

## セットアップ

### 前提条件
- Java 17以上
- Node.js 18以上
- Docker & Docker Compose
- Gradle 8.x

### 起動方法
```bash
# プロジェクトルートで実行
./gradlew build
docker-compose up -d
```

### アクセス
- フロントエンド: http://localhost:4200
- バックエンドAPI: http://localhost:8080
- データベース: localhost:5432

## 開発環境
```bash
# バックエンド開発サーバー起動
./gradlew bootRun

# フロントエンド開発サーバー起動
cd frontend
npm install
npm start
```

## ライセンス
MIT License "# final_tax_return" 
