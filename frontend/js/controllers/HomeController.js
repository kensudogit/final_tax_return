app.controller('HomeController', ['$scope', '$location', 'AuthService', function($scope, $location, AuthService) {
    
    $scope.loading = false;
    $scope.alert = { success: false, error: false, message: '' };
    
    // 初期化
    $scope.init = function() {
        // 既にログインしている場合はダッシュボードにリダイレクト
        if (AuthService.isAuthenticated()) {
            $location.path('/dashboard');
        }
    };
    
    // ログインページに移動
    $scope.goToLogin = function() {
        $location.path('/login');
    };
    
    // 新規登録ページに移動
    $scope.goToRegister = function() {
        $location.path('/register');
    };
    
    $scope.init();
}]); 