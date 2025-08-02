app.service('TaxReturnService', ['$http', 'AuthService', function($http, AuthService) {
    
    // 認証ヘッダーを取得
    var getAuthHeaders = function() {
        var token = AuthService.getToken();
        return token ? { 'Authorization': 'Bearer ' + token } : {};
    };
    
    // 確定申告書一覧を取得
    this.getTaxReturns = function() {
        return $http.get('/api/tax-returns', {
            headers: getAuthHeaders()
        });
    };
    
    // 確定申告書を取得
    this.getTaxReturn = function(id) {
        return $http.get('/api/tax-returns/' + id, {
            headers: getAuthHeaders()
        });
    };
    
    // 確定申告書を作成
    this.createTaxReturn = function(taxReturn) {
        return $http.post('/api/tax-returns', taxReturn, {
            headers: getAuthHeaders()
        });
    };
    
    // 確定申告書を更新
    this.updateTaxReturn = function(id, taxReturn) {
        return $http.put('/api/tax-returns/' + id, taxReturn, {
            headers: getAuthHeaders()
        });
    };
    
    // 確定申告書を削除
    this.deleteTaxReturn = function(id) {
        return $http.delete('/api/tax-returns/' + id, {
            headers: getAuthHeaders()
        });
    };
    
    // 税額計算
    this.calculateTax = function(taxReturn) {
        return $http.post('/api/tax-returns/calculate', taxReturn, {
            headers: getAuthHeaders()
        });
    };
    
    // PDF生成
    this.generatePdf = function(id) {
        return $http.get('/api/tax-returns/' + id + '/pdf', {
            headers: getAuthHeaders(),
            responseType: 'blob'
        });
    };
    
    // 最適化提案を取得
    this.getOptimizationSuggestions = function(taxReturn) {
        return $http.post('/api/tax-returns/optimize', taxReturn, {
            headers: getAuthHeaders()
        });
    };
    
    // 確定申告書の提出
    this.submitTaxReturn = function(id) {
        return $http.post('/api/tax-returns/' + id + '/submit', {}, {
            headers: getAuthHeaders()
        });
    };
    
    // 確定申告書の承認
    this.approveTaxReturn = function(id) {
        return $http.post('/api/tax-returns/' + id + '/approve', {}, {
            headers: getAuthHeaders()
        });
    };
    
    // 確定申告書の却下
    this.rejectTaxReturn = function(id, reason) {
        return $http.post('/api/tax-returns/' + id + '/reject', {
            reason: reason
        }, {
            headers: getAuthHeaders()
        });
    };
}]); 