app.controller('AdminController', ['$scope', '$http', '$location', 'AuthService', function($scope, $http, $location, AuthService) {
    
    $scope.users = [];
    $scope.taxReturns = [];
    $scope.loading = false;
    $scope.alert = { success: false, error: false, message: '' };
    
    // 管理者権限チェック
    if (!AuthService.isAuthenticated() || AuthService.getCurrentUser().role !== 'ADMIN') {
        $location.path('/dashboard');
        return;
    }
    
    // ユーザー一覧の取得
    $scope.loadUsers = function() {
        $scope.loading = true;
        
        $http.get('/api/admin/users')
            .then(function(response) {
                $scope.users = response.data;
                $scope.loading = false;
            })
            .catch(function(error) {
                $scope.alert.error = true;
                $scope.alert.message = 'ユーザー一覧の取得に失敗しました: ' + error.data.message;
                $scope.loading = false;
            });
    };
    
    // 確定申告書一覧の取得
    $scope.loadTaxReturns = function() {
        $scope.loading = true;
        
        $http.get('/api/admin/tax-returns')
            .then(function(response) {
                $scope.taxReturns = response.data;
                $scope.loading = false;
            })
            .catch(function(error) {
                $scope.alert.error = true;
                $scope.alert.message = '確定申告書一覧の取得に失敗しました: ' + error.data.message;
                $scope.loading = false;
            });
    };
    
    // ユーザーの削除
    $scope.deleteUser = function(userId) {
        if (confirm('このユーザーを削除しますか？')) {
            $http.delete('/api/admin/users/' + userId)
                .then(function(response) {
                    $scope.alert.success = true;
                    $scope.alert.message = 'ユーザーが正常に削除されました。';
                    $scope.loadUsers();
                })
                .catch(function(error) {
                    $scope.alert.error = true;
                    $scope.alert.message = 'ユーザー削除に失敗しました: ' + error.data.message;
                });
        }
    };
    
    // 確定申告書の削除
    $scope.deleteTaxReturn = function(taxReturnId) {
        if (confirm('この確定申告書を削除しますか？')) {
            $http.delete('/api/admin/tax-returns/' + taxReturnId)
                .then(function(response) {
                    $scope.alert.success = true;
                    $scope.alert.message = '確定申告書が正常に削除されました。';
                    $scope.loadTaxReturns();
                })
                .catch(function(error) {
                    $scope.alert.error = true;
                    $scope.alert.message = '確定申告書削除に失敗しました: ' + error.data.message;
                });
        }
    };
    
    // ユーザーの権限変更
    $scope.changeUserRole = function(userId, newRole) {
        $http.put('/api/admin/users/' + userId + '/role', { role: newRole })
            .then(function(response) {
                $scope.alert.success = true;
                $scope.alert.message = 'ユーザー権限が正常に変更されました。';
                $scope.loadUsers();
            })
            .catch(function(error) {
                $scope.alert.error = true;
                $scope.alert.message = 'ユーザー権限変更に失敗しました: ' + error.data.message;
            });
    };
    
    // 初期化
    $scope.init = function() {
        $scope.loadUsers();
        $scope.loadTaxReturns();
    };
    
    $scope.init();
}]); 