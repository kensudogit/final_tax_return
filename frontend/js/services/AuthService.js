app.service('AuthService', ['$http', '$cookies', '$q', function($http, $cookies, $q) {
    
    var currentUser = null;
    var token = $cookies.get('authToken');
    
    // ログイン
    this.login = function(email, password) {
        return $http.post('/api/auth/login', {
            email: email,
            password: password
        }).then(function(response) {
            var user = response.data.user;
            var token = response.data.token;
            
            // トークンを保存
            $cookies.put('authToken', token);
            
            // ユーザー情報を保存
            currentUser = user;
            
            return response;
        });
    };
    
    // 新規登録
    this.register = function(userData) {
        return $http.post('/api/auth/register', userData)
            .then(function(response) {
                if (response.data.success) {
                    // 簡易的なトークン生成（実際の実装ではJWTを使用）
                    var token = 'dummy-token-' + response.data.user.id;
                    $cookies.put('authToken', token);
                    currentUser = response.data.user;
                }
                return response.data;
            });
    };
    
    // ログアウト
    this.logout = function() {
        $cookies.remove('authToken');
        currentUser = null;
        
        return $q.resolve();
    };
    
    // 認証状態の確認
    this.isAuthenticated = function() {
        return token !== undefined && currentUser !== null;
    };
    
    // 現在のユーザー情報を取得
    this.getCurrentUser = function() {
        return currentUser;
    };
    
    // ユーザー情報を更新
    this.updateCurrentUser = function(user) {
        currentUser = user;
    };
    
    // トークンを取得
    this.getToken = function() {
        return token;
    };
    
    // 初期化時にユーザー情報を取得
    this.init = function() {
        if (token) {
            return $http.get('/api/auth/me', {
                headers: { 'Authorization': 'Bearer ' + token }
            }).then(function(response) {
                currentUser = response.data;
                return response;
            }).catch(function(error) {
                // トークンが無効な場合は削除
                $cookies.remove('authToken');
                token = null;
                currentUser = null;
                return $q.reject(error);
            });
        }
        return $q.resolve();
    };
    
    // 認証が必要なページのチェック
    this.requireAuth = function() {
        if (!this.isAuthenticated()) {
            return $q.reject('認証が必要です');
        }
        return $q.resolve();
    };
    
    // 管理者権限が必要なページのチェック
    this.requireAdmin = function() {
        if (!this.isAuthenticated()) {
            return $q.reject('認証が必要です');
        }
        if (currentUser && currentUser.role !== 'ADMIN') {
            return $q.reject('管理者権限が必要です');
        }
        return $q.resolve();
    };
    
    // 初期化を実行
    this.init();
}]); 