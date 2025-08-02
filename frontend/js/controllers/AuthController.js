app.controller('AuthController', ['$scope', '$location', 'AuthService', function($scope, $location, AuthService) {
    
    $scope.loginForm = {
        email: '',
        password: ''
    };
    
    $scope.registerForm = {
        firstName: '',
        lastName: '',
        email: '',
        password: '',
        confirmPassword: '',
        birthDate: '',
        address: ''
    };
    
    $scope.loading = false;
    $scope.alert = { success: false, error: false, message: '' };
    
    // ログイン
    $scope.login = function() {
        $scope.loading = true;
        
        AuthService.login($scope.loginForm.email, $scope.loginForm.password)
            .then(function(response) {
                $scope.alert.success = true;
                $scope.alert.message = 'ログインに成功しました。';
                $location.path('/dashboard');
            })
            .catch(function(error) {
                $scope.alert.error = true;
                $scope.alert.message = 'ログインに失敗しました: ' + error.data.message;
                $scope.loading = false;
            });
    };
    
    // 新規登録
    $scope.register = function() {
        if ($scope.registerForm.password !== $scope.registerForm.confirmPassword) {
            $scope.alert.error = true;
            $scope.alert.message = 'パスワードと確認パスワードが一致しません。';
            return;
        }
        
        $scope.loading = true;
        
        AuthService.register($scope.registerForm)
            .then(function(response) {
                $scope.alert.success = true;
                $scope.alert.message = 'アカウントが正常に作成されました。ログインしてください。';
                $scope.registerForm = {
                    firstName: '',
                    lastName: '',
                    email: '',
                    password: '',
                    confirmPassword: '',
                    birthDate: '',
                    address: ''
                };
                $scope.loading = false;
            })
            .catch(function(error) {
                $scope.alert.error = true;
                $scope.alert.message = 'アカウント作成に失敗しました: ' + error.data.message;
                $scope.loading = false;
            });
    };
    
    // アラートメッセージのクリア
    $scope.clearAlert = function() {
        $scope.alert.success = false;
        $scope.alert.error = false;
        $scope.alert.message = '';
    };
}]); 