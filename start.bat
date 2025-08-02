@echo off
echo ========================================
echo 確定申告システム 起動スクリプト
echo ========================================

echo.
echo 1. Docker Composeでサービスを起動しています...
docker-compose up -d

echo.
echo 2. サービスの起動状況を確認しています...
timeout /t 10 /nobreak > nul

echo.
echo 3. 各サービスのステータス:
docker-compose ps

echo.
echo ========================================
echo 起動完了！
echo ========================================
echo.
echo アクセスURL:
echo - フロントエンド: http://localhost:4200
echo - バックエンドAPI: http://localhost:8080
echo - データベース: localhost:5432
echo.
echo 管理者アカウント:
echo - ユーザー名: admin
echo - パスワード: admin123
echo.
echo サービスを停止する場合は以下のコマンドを実行してください:
echo docker-compose down
echo.
pause 