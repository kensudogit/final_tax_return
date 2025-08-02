app.controller('ProfileController', ['$scope', '$http', '$location', 'UserService', 'AuthService', function($scope, $http, $location, UserService, AuthService) {
    
    $scope.user = {};
    $scope.loading = false;
    $scope.alert = { success: false, error: false, message: '' };
    
    // プロフィール情報の取得
    $scope.loadProfile = function() {
        $scope.loading = true;
        
        UserService.getProfile()
            .then(function(response) {
                $scope.user = response.data;
                $scope.loading = false;
            })
            .catch(function(error) {
                $scope.alert.error = true;
                $scope.alert.message = 'プロフィール情報の取得に失敗しました: ' + error.data.message;
                $scope.loading = false;
            });
    };
    
    // プロフィール情報の更新
    $scope.updateProfile = function() {
        $scope.loading = true;
        
        UserService.updateProfile($scope.user)
            .then(function(response) {
                $scope.alert.success = true;
                $scope.alert.message = 'プロフィール情報が正常に更新されました。';
                $scope.user = response.data;
                $scope.loading = false;
                
                // 認証サービスも更新
                AuthService.updateCurrentUser($scope.user);
            })
            .catch(function(error) {
                $scope.alert.error = true;
                $scope.alert.message = 'プロフィール情報の更新に失敗しました: ' + error.data.message;
                $scope.loading = false;
            });
    };
    
    // パスワード変更
    $scope.changePassword = function() {
        if ($scope.newPassword !== $scope.confirmPassword) {
            $scope.alert.error = true;
            $scope.alert.message = '新しいパスワードと確認パスワードが一致しません。';
            return;
        }
        
        $scope.loading = true;
        
        UserService.changePassword($scope.currentPassword, $scope.newPassword)
            .then(function(response) {
                $scope.alert.success = true;
                $scope.alert.message = 'パスワードが正常に変更されました。';
                $scope.currentPassword = '';
                $scope.newPassword = '';
                $scope.confirmPassword = '';
                $scope.loading = false;
            })
            .catch(function(error) {
                $scope.alert.error = true;
                $scope.alert.message = 'パスワード変更に失敗しました: ' + error.data.message;
                $scope.loading = false;
            });
    };
    
    // アカウント削除
    $scope.deleteAccount = function() {
        if (confirm('本当にアカウントを削除しますか？この操作は取り消せません。')) {
            $scope.loading = true;
            
            UserService.deleteAccount()
                .then(function(response) {
                    AuthService.logout();
                    $location.path('/login');
                })
                .catch(function(error) {
                    $scope.alert.error = true;
                    $scope.alert.message = 'アカウント削除に失敗しました: ' + error.data.message;
                    $scope.loading = false;
                });
        }
    };
    
    // 初期化
    $scope.init = function() {
        // 現在のユーザー情報を取得
        if (AuthService.isAuthenticated()) {
            $scope.currentUser = AuthService.getCurrentUser();
            $scope.loadProfile();
        } else {
            $location.path('/login');
        }
    };
    
    $scope.init();
}]); 