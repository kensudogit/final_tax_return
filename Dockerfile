# マルチステージビルド
FROM gradle:8.5-jdk17 AS build

# 作業ディレクトリを設定
WORKDIR /app

# Gradleファイルをコピー
COPY build.gradle settings.gradle ./
COPY gradle ./gradle
COPY gradlew ./

# 依存関係をダウンロード
RUN gradle dependencies --no-daemon

# ソースコードをコピー
COPY src ./src

# アプリケーションをビルド
RUN gradle build --no-daemon

# 実行ステージ
FROM eclipse-temurin:17-jre

# 作業ディレクトリを設定
WORKDIR /app

# アプリケーションファイルをコピー
COPY --from=build /app/build/libs/*.jar app.jar

# アップロードディレクトリを作成
RUN mkdir -p /app/uploads

# ポートを公開
EXPOSE 8080

# ヘルスチェック
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD ps aux | grep java | grep -v grep || exit 1

# アプリケーションを起動
ENTRYPOINT ["java", "-jar", "app.jar"] 