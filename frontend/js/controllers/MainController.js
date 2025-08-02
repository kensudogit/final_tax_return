app.controller('MainController', ['$scope', '$location', 'AuthService', function($scope, $location, AuthService) {
    
    $scope.currentUser = null;
    $scope.loading = false;
    $scope.alert = { success: false, error: false, message: '' };
    
    // 認証状態の確認
    $scope.isAuthenticated = function() {
        return AuthService.isAuthenticated();
    };
    
    // 管理者権限の確認
    $scope.isAdmin = function() {
        return AuthService.isAuthenticated() && AuthService.getCurrentUser().role === 'ADMIN';
    };
    
    // ログアウト
    $scope.logout = function() {
        AuthService.logout();
        $location.path('/login');
    };
    
    // アラートメッセージのクリア
    $scope.clearAlert = function() {
        $scope.alert.success = false;
        $scope.alert.error = false;
        $scope.alert.message = '';
    };
    
    // 初期化
    $scope.init = function() {
        if (AuthService.isAuthenticated()) {
            $scope.currentUser = AuthService.getCurrentUser();
        }
    };
    
    $scope.init();
}]); 