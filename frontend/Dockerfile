# Nginxベースイメージを使用
FROM nginx:alpine

# 作業ディレクトリを設定
WORKDIR /usr/share/nginx/html

# package.jsonをコピー
COPY package*.json ./

# 依存関係をインストール
RUN apk add --no-cache nodejs npm && \
    npm install

# アプリケーションファイルをコピー
COPY . .

# Nginx設定をコピー
COPY nginx.conf /etc/nginx/nginx.conf

# ポートを公開
EXPOSE 80

# ヘルスチェック
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:80 || exit 1

# Nginxを起動
CMD ["nginx", "-g", "daemon off;"] 