app.controller('TaxReturnController', ['$scope', '$http', '$location', 'TaxReturnService', 'AuthService', function($scope, $http, $location, TaxReturnService, AuthService) {
    
    $scope.taxReturn = {
        taxYear: new Date().getFullYear(),
        filingStatus: 'SINGLE',
        incomes: [],
        deductions: [],
        dependents: []
    };
    
    $scope.incomeTypes = [
        { value: 'SALARY', displayName: '給与所得' },
        { value: 'BUSINESS', displayName: '事業所得' },
        { value: 'RENTAL', displayName: '不動産所得' },
        { value: 'INTEREST', displayName: '利子所得' },
        { value: 'DIVIDEND', displayName: '配当所得' },
        { value: 'CAPITAL_GAIN', displayName: '譲渡所得' },
        { value: 'TEMPORARY', displayName: '一時所得' },
        { value: 'MISCELLANEOUS', displayName: '雑所得' }
    ];
    
    $scope.deductionTypes = [
        { value: 'BASIC', displayName: '基礎控除' },
        { value: 'SPOUSE', displayName: '配偶者控除' },
        { value: 'DEPENDENT', displayName: '扶養控除' },
        { value: 'MEDICAL', displayName: '医療費控除' },
        { value: 'INSURANCE', displayName: '生命保険料控除' },
        { value: 'PENSION', displayName: '年金保険料控除' },
        { value: 'DONATION', displayName: '寄附金控除' },
        { value: 'MORTGAGE', displayName: '住宅ローン控除' }
    ];
    
    $scope.filingStatuses = [
        { value: 'SINGLE', displayName: '単身' },
        { value: 'MARRIED', displayName: '配偶者有り' },
        { value: 'HEAD_OF_HOUSEHOLD', displayName: '世帯主' }
    ];
    
    $scope.newIncome = {
        incomeType: 'SALARY',
        amount: 0,
        source: '',
        description: ''
    };
    
    $scope.newDeduction = {
        deductionType: 'BASIC',
        amount: 0,
        description: ''
    };
    
    $scope.newDependent = {
        name: '',
        relationship: '',
        birthDate: '',
        isStudent: false
    };
    
    $scope.loading = false;
    $scope.alert = { success: false, error: false, message: '' };
    
    // 確定申告書の作成
    $scope.createTaxReturn = function() {
        $scope.loading = true;
        
        TaxReturnService.createTaxReturn($scope.taxReturn)
            .then(function(response) {
                $scope.alert.success = true;
                $scope.alert.message = '確定申告書が正常に作成されました。';
                $scope.taxReturn = response.data;
                $scope.loading = false;
            })
            .catch(function(error) {
                $scope.alert.error = true;
                $scope.alert.message = '確定申告書の作成に失敗しました: ' + error.data.message;
                $scope.loading = false;
            });
    };
    
    // 収入の追加
    $scope.addIncome = function() {
        if ($scope.newIncome.amount > 0) {
            $scope.taxReturn.incomes.push({
                incomeType: $scope.newIncome.incomeType,
                amount: parseFloat($scope.newIncome.amount),
                source: $scope.newIncome.source,
                description: $scope.newIncome.description
            });
            
            // フォームをリセット
            $scope.newIncome = {
                incomeType: 'SALARY',
                amount: 0,
                source: '',
                description: ''
            };
        }
    };
    
    // 収入の削除
    $scope.removeIncome = function(index) {
        $scope.taxReturn.incomes.splice(index, 1);
    };
    
    // 控除の追加
    $scope.addDeduction = function() {
        if ($scope.newDeduction.amount > 0) {
            $scope.taxReturn.deductions.push({
                deductionType: $scope.newDeduction.deductionType,
                amount: parseFloat($scope.newDeduction.amount),
                description: $scope.newDeduction.description
            });
            
            // フォームをリセット
            $scope.newDeduction = {
                deductionType: 'BASIC',
                amount: 0,
                description: ''
            };
        }
    };
    
    // 控除の削除
    $scope.removeDeduction = function(index) {
        $scope.taxReturn.deductions.splice(index, 1);
    };
    
    // 扶養家族の追加
    $scope.addDependent = function() {
        if ($scope.newDependent.name) {
            $scope.taxReturn.dependents.push({
                name: $scope.newDependent.name,
                relationship: $scope.newDependent.relationship,
                birthDate: $scope.newDependent.birthDate,
                isStudent: $scope.newDependent.isStudent
            });
            
            // フォームをリセット
            $scope.newDependent = {
                name: '',
                relationship: '',
                birthDate: '',
                isStudent: false
            };
        }
    };
    
    // 扶養家族の削除
    $scope.removeDependent = function(index) {
        $scope.taxReturn.dependents.splice(index, 1);
    };
    
    // 税額計算
    $scope.calculateTax = function() {
        $scope.loading = true;
        
        TaxReturnService.calculateTax($scope.taxReturn)
            .then(function(response) {
                $scope.taxCalculation = response.data;
                $scope.loading = false;
            })
            .catch(function(error) {
                $scope.alert.error = true;
                $scope.alert.message = '税額計算に失敗しました: ' + error.data.message;
                $scope.loading = false;
            });
    };
    
    // PDF生成
    $scope.generatePdf = function() {
        $scope.loading = true;
        
        TaxReturnService.generatePdf($scope.taxReturn.id)
            .then(function(response) {
                // PDFをダウンロード
                var blob = new Blob([response.data], { type: 'application/pdf' });
                var url = window.URL.createObjectURL(blob);
                var a = document.createElement('a');
                a.href = url;
                a.download = '確定申告書_' + $scope.taxReturn.taxYear + '年分.pdf';
                document.body.appendChild(a);
                a.click();
                window.URL.revokeObjectURL(url);
                document.body.removeChild(a);
                
                $scope.alert.success = true;
                $scope.alert.message = 'PDFが正常に生成されました。';
                $scope.loading = false;
            })
            .catch(function(error) {
                $scope.alert.error = true;
                $scope.alert.message = 'PDF生成に失敗しました: ' + error.data.message;
                $scope.loading = false;
            });
    };
    
    // 初期化
    $scope.init = function() {
        // 現在のユーザー情報を取得
        if (AuthService.isAuthenticated()) {
            $scope.currentUser = AuthService.getCurrentUser();
        }
    };
    
    $scope.init();
}]); 