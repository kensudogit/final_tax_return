@echo off
echo ========================================
echo 確定申告システム 停止スクリプト
echo ========================================

echo.
echo 1. Docker Composeでサービスを停止しています...
docker-compose down

echo.
echo 2. コンテナの停止状況を確認しています...
docker-compose ps

echo.
echo ========================================
echo 停止完了！
echo ========================================
echo.
echo すべてのサービスが停止されました。
echo データベースのデータは保持されています。
echo.
echo データベースのデータも削除する場合は以下のコマンドを実行してください:
echo docker-compose down -v
echo.
pause 