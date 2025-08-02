app.service('UserService', ['$http', 'AuthService', function($http, AuthService) {
    
    // 認証ヘッダーを取得
    var getAuthHeaders = function() {
        var token = AuthService.getToken();
        return token ? { 'Authorization': 'Bearer ' + token } : {};
    };
    
    // プロフィール情報を取得
    this.getProfile = function() {
        return $http.get('/api/users/profile', {
            headers: getAuthHeaders()
        });
    };
    
    // プロフィール情報を更新
    this.updateProfile = function(userData) {
        return $http.put('/api/users/profile', userData, {
            headers: getAuthHeaders()
        });
    };
    
    // パスワード変更
    this.changePassword = function(currentPassword, newPassword) {
        return $http.put('/api/users/password', {
            currentPassword: currentPassword,
            newPassword: newPassword
        }, {
            headers: getAuthHeaders()
        });
    };
    
    // アカウント削除
    this.deleteAccount = function() {
        return $http.delete('/api/users/account', {
            headers: getAuthHeaders()
        });
    };
    
    // ユーザー一覧を取得（管理者用）
    this.getUsers = function() {
        return $http.get('/api/admin/users', {
            headers: getAuthHeaders()
        });
    };
    
    // ユーザーを取得（管理者用）
    this.getUser = function(id) {
        return $http.get('/api/admin/users/' + id, {
            headers: getAuthHeaders()
        });
    };
    
    // ユーザーを更新（管理者用）
    this.updateUser = function(id, userData) {
        return $http.put('/api/admin/users/' + id, userData, {
            headers: getAuthHeaders()
        });
    };
    
    // ユーザーを削除（管理者用）
    this.deleteUser = function(id) {
        return $http.delete('/api/admin/users/' + id, {
            headers: getAuthHeaders()
        });
    };
    
    // ユーザーの権限を変更（管理者用）
    this.changeUserRole = function(id, role) {
        return $http.put('/api/admin/users/' + id + '/role', {
            role: role
        }, {
            headers: getAuthHeaders()
        });
    };
}]); 