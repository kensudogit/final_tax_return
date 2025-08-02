// ダッシュボードコントローラー
angular.module('taxReturnApp').controller('DashboardController', function($scope, $http, $location, AuthService, Utils) {
    $scope.loading = true;
    $scope.dashboardData = {};
    $scope.charts = {};
    
    // 初期化
    $scope.init = function() {
        loadDashboardData();
        loadNotifications();
        loadRecentTaxReturns();
        loadAnalytics();
    };
    
    // ダッシュボードデータの読み込み
    function loadDashboardData() {
        $http.get('/api/dashboard/summary')
            .then(function(response) {
                $scope.dashboardData = response.data;
                $scope.loading = false;
            })
            .catch(function(error) {
                console.error('ダッシュボードデータの読み込みに失敗しました:', error);
                $scope.loading = false;
            });
    }
    
    // 通知の読み込み
    function loadNotifications() {
        $http.get('/api/notifications/unread')
            .then(function(response) {
                $scope.notifications = response.data;
            })
            .catch(function(error) {
                console.error('通知の読み込みに失敗しました:', error);
            });
    }
    
    // 最近の確定申告書の読み込み
    function loadRecentTaxReturns() {
        $http.get('/api/tax-returns/recent')
            .then(function(response) {
                $scope.recentTaxReturns = response.data;
            })
            .catch(function(error) {
                console.error('最近の確定申告書の読み込みに失敗しました:', error);
            });
    }
    
    // 分析データの読み込み
    function loadAnalytics() {
        $http.get('/api/analytics/user-trend')
            .then(function(response) {
                $scope.trendData = response.data;
                initializeCharts();
            })
            .catch(function(error) {
                console.error('分析データの読み込みに失敗しました:', error);
            });
    }
    
    // チャートの初期化
    function initializeCharts() {
        if ($scope.trendData) {
            initializeIncomeChart();
            initializeTaxChart();
            initializeEffectiveRateChart();
        }
    }
    
    // 収入推移チャート
    function initializeIncomeChart() {
        var ctx = document.getElementById('incomeChart').getContext('2d');
        $scope.charts.income = new Chart(ctx, {
            type: 'line',
            data: {
                labels: $scope.trendData.years,
                datasets: [{
                    label: '収入推移',
                    data: $scope.trendData.income,
                    borderColor: 'rgb(75, 192, 192)',
                    backgroundColor: 'rgba(75, 192, 192, 0.2)',
                    tension: 0.1
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    title: {
                        display: true,
                        text: '収入推移'
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: {
                            callback: function(value) {
                                return '¥' + value.toLocaleString();
                            }
                        }
                    }
                }
            }
        });
    }
    
    // 税額推移チャート
    function initializeTaxChart() {
        var ctx = document.getElementById('taxChart').getContext('2d');
        $scope.charts.tax = new Chart(ctx, {
            type: 'bar',
            data: {
                labels: $scope.trendData.years,
                datasets: [{
                    label: '税額推移',
                    data: $scope.trendData.tax,
                    backgroundColor: 'rgba(255, 99, 132, 0.2)',
                    borderColor: 'rgb(255, 99, 132)',
                    borderWidth: 1
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    title: {
                        display: true,
                        text: '税額推移'
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: {
                            callback: function(value) {
                                return '¥' + value.toLocaleString();
                            }
                        }
                    }
                }
            }
        });
    }
    
    // 実効税率チャート
    function initializeEffectiveRateChart() {
        var ctx = document.getElementById('effectiveRateChart').getContext('2d');
        $scope.charts.effectiveRate = new Chart(ctx, {
            type: 'doughnut',
            data: {
                labels: $scope.trendData.years,
                datasets: [{
                    data: $scope.trendData.effectiveTaxRate,
                    backgroundColor: [
                        'rgba(255, 99, 132, 0.8)',
                        'rgba(54, 162, 235, 0.8)',
                        'rgba(255, 205, 86, 0.8)',
                        'rgba(75, 192, 192, 0.8)'
                    ]
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    title: {
                        display: true,
                        text: '実効税率'
                    },
                    tooltip: {
                        callbacks: {
                            label: function(context) {
                                return context.label + ': ' + context.parsed.toFixed(2) + '%';
                            }
                        }
                    }
                }
            }
        });
    }
    
    // 税額シミュレーション
    $scope.openTaxSimulation = function() {
        $scope.simulationData = {
            income: 0,
            dependents: 0,
            medicalExpenses: 0,
            socialInsurance: 0
        };
        $('#simulationModal').modal('show');
    };
    
    // シミュレーション実行
    $scope.runSimulation = function() {
        $http.post('/api/tax-calculation/simulate', $scope.simulationData)
            .then(function(response) {
                $scope.simulationResult = response.data;
                $('#simulationResultModal').modal('show');
            })
            .catch(function(error) {
                console.error('シミュレーションの実行に失敗しました:', error);
                Utils.showAlert('シミュレーションの実行に失敗しました', 'error');
            });
    };
    
    // 最適化提案の表示
    $scope.showOptimizationSuggestions = function() {
        $http.get('/api/tax-returns/optimization-suggestions')
            .then(function(response) {
                $scope.optimizationData = response.data;
                $('#optimizationModal').modal('show');
            })
            .catch(function(error) {
                console.error('最適化提案の取得に失敗しました:', error);
            });
    };
    
    // 確定申告書の作成
    $scope.createNewTaxReturn = function() {
        $location.path('/tax-returns/new');
    };
    
    // 確定申告書の詳細表示
    $scope.viewTaxReturn = function(taxReturnId) {
        $location.path('/tax-returns/' + taxReturnId);
    };
    
    // 通知を既読にする
    $scope.markNotificationAsRead = function(notificationId) {
        $http.put('/api/notifications/' + notificationId + '/read')
            .then(function() {
                loadNotifications();
            })
            .catch(function(error) {
                console.error('通知の既読化に失敗しました:', error);
            });
    };
    
    // 通知を削除
    $scope.deleteNotification = function(notificationId) {
        if (confirm('この通知を削除しますか？')) {
            $http.delete('/api/notifications/' + notificationId)
                .then(function() {
                    loadNotifications();
                })
                .catch(function(error) {
                    console.error('通知の削除に失敗しました:', error);
                });
        }
    };
    
    // 比較分析の表示
    $scope.showComparativeAnalysis = function() {
        $http.get('/api/analytics/comparative')
            .then(function(response) {
                $scope.comparativeData = response.data;
                $('#comparativeModal').modal('show');
            })
            .catch(function(error) {
                console.error('比較分析の取得に失敗しました:', error);
            });
    };
    
    // 予測分析の表示
    $scope.showTaxPrediction = function() {
        $http.get('/api/analytics/prediction')
            .then(function(response) {
                $scope.predictionData = response.data;
                $('#predictionModal').modal('show');
            })
            .catch(function(error) {
                console.error('予測分析の取得に失敗しました:', error);
            });
    };
    
    // クイックアクション
    $scope.quickActions = [
        {
            title: '新しい確定申告書を作成',
            icon: 'fas fa-plus',
            action: function() { $scope.createNewTaxReturn(); }
        },
        {
            title: '税額シミュレーション',
            icon: 'fas fa-calculator',
            action: function() { $scope.openTaxSimulation(); }
        },
        {
            title: '最適化提案を確認',
            icon: 'fas fa-lightbulb',
            action: function() { $scope.showOptimizationSuggestions(); }
        },
        {
            title: '比較分析',
            icon: 'fas fa-chart-bar',
            action: function() { $scope.showComparativeAnalysis(); }
        }
    ];
    
    // 初期化実行
    $scope.init();
}); 