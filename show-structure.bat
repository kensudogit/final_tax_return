@echo off
echo ========================================
echo 確定申告システム プロジェクト構造
echo ========================================

echo.
echo プロジェクトルート:
tree /f /a

echo.
echo ========================================
echo 主要ファイル一覧
echo ========================================
echo.
echo バックエンド (Spring Boot):
echo - build.gradle (Gradle設定)
echo - src/main/java/com/taxreturn/TaxReturnApplication.java (メインクラス)
echo - src/main/resources/application.yml (設定ファイル)
echo - src/main/resources/db/migration/V1__Create_initial_tables.sql (DBマイグレーション)
echo.
echo フロントエンド (AngularJS):
echo - frontend/index.html (メインHTML)
echo - frontend/js/app.js (AngularJSアプリ)
echo - frontend/package.json (依存関係)
echo.
echo Docker設定:
echo - docker-compose.yml (コンテナ設定)
echo - Dockerfile (バックエンド用)
echo - frontend/Dockerfile (フロントエンド用)
echo - nginx/nginx.conf (リバースプロキシ)
echo.
echo 起動スクリプト:
echo - start.bat (起動)
echo - stop.bat (停止)
echo.
pause 