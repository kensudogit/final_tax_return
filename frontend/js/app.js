// 確定申告システム AngularJS アプリケーション
var app = angular.module('taxReturnApp', [
    'ngRoute',
    'ngSanitize',
    'ngAnimate',
    'ngMessages',
    'ngCookies'
]);

// ルート設定
app.config(['$routeProvider', '$locationProvider', function($routeProvider, $locationProvider) {
    $routeProvider
        .when('/', {
            templateUrl: 'views/home.html',
            controller: 'HomeController'
        })
        .when('/login', {
            templateUrl: 'views/auth/login.html',
            controller: 'AuthController'
        })
        .when('/register', {
            templateUrl: 'views/auth/register.html',
            controller: 'AuthController'
        })
        .when('/dashboard', {
            templateUrl: 'views/dashboard/dashboard.html',
            controller: 'DashboardController',
            resolve: {
                auth: ['AuthService', function(AuthService) {
                    return AuthService.requireAuth();
                }]
            }
        })
        .when('/tax-returns', {
            templateUrl: 'views/tax-returns/list.html',
            controller: 'TaxReturnController',
            resolve: {
                auth: ['AuthService', function(AuthService) {
                    return AuthService.requireAuth();
                }]
            }
        })
        .when('/tax-returns/new', {
            templateUrl: 'views/tax-returns/form.html',
            controller: 'TaxReturnController',
            resolve: {
                auth: ['AuthService', function(AuthService) {
                    return AuthService.requireAuth();
                }]
            }
        })
        .when('/tax-returns/:id', {
            templateUrl: 'views/tax-returns/detail.html',
            controller: 'TaxReturnController',
            resolve: {
                auth: ['AuthService', function(AuthService) {
                    return AuthService.requireAuth();
                }]
            }
        })
        .when('/tax-returns/:id/edit', {
            templateUrl: 'views/tax-returns/form.html',
            controller: 'TaxReturnController',
            resolve: {
                auth: ['AuthService', function(AuthService) {
                    return AuthService.requireAuth();
                }]
            }
        })
        .when('/profile', {
            templateUrl: 'views/profile/profile.html',
            controller: 'ProfileController',
            resolve: {
                auth: ['AuthService', function(AuthService) {
                    return AuthService.requireAuth();
                }]
            }
        })
        .when('/admin', {
            templateUrl: 'views/admin/dashboard.html',
            controller: 'AdminController',
            resolve: {
                auth: ['AuthService', function(AuthService) {
                    return AuthService.requireAdmin();
                }]
            }
        })
        .otherwise({
            redirectTo: '/'
        });
    
    // HTML5モードを有効化
    $locationProvider.html5Mode(false);
}]);

// HTTP設定
app.config(['$httpProvider', function($httpProvider) {
    // インターセプターを追加
    $httpProvider.interceptors.push('AuthInterceptor');
}]);

// 定数設定
app.constant('API_BASE_URL', 'http://localhost:8080/api');
app.constant('APP_CONFIG', {
    version: '1.0.0',
    name: '確定申告システム',
    year: new Date().getFullYear()
});

// ディレクティブ
app.directive('loadingSpinner', function() {
    return {
        restrict: 'E',
        template: '<div class="text-center"><div class="spinner-border text-primary" role="status"><span class="visually-hidden">読み込み中...</span></div></div>'
    };
});

app.directive('validationMessage', function() {
    return {
        restrict: 'A',
        require: 'ngModel',
        link: function(scope, element, attrs, ngModel) {
            scope.$watch(function() {
                return ngModel.$valid && ngModel.$dirty;
            }, function(valid) {
                if (valid) {
                    element.removeClass('is-invalid').addClass('is-valid');
                } else if (ngModel.$dirty) {
                    element.removeClass('is-valid').addClass('is-invalid');
                }
            });
        }
    };
});

// ユーティリティサービス
app.service('Utils', function() {
    this.formatCurrency = function(amount) {
        if (!amount && amount !== 0) return '¥0';
        return '¥' + Number(amount).toLocaleString();
    };
    
    this.formatDate = function(date) {
        if (!date) return '';
        return moment(date).format('YYYY年MM月DD日');
    };
    
    this.showAlert = function(message, type) {
        // アラート表示の実装
    };
    
    this.confirm = function(message) {
        return confirm(message);
    };
    
    this.validateEmail = function(email) {
        var re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return re.test(email);
    };
    
    this.validatePhone = function(phone) {
        var re = /^[0-9-+()\s]+$/;
        return re.test(phone);
    };
}); 