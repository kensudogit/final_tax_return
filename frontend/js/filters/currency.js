app.filter('currency', function() {
    return function(input) {
        if (input === null || input === undefined || isNaN(input)) {
            return '¥0';
        }
        
        // 数値を文字列に変換
        var num = parseFloat(input);
        
        // 3桁区切りでカンマを挿入
        var formatted = num.toLocaleString('ja-JP');
        
        return '¥' + formatted;
    };
});

app.filter('percentage', function() {
    return function(input) {
        if (input === null || input === undefined || isNaN(input)) {
            return '0%';
        }
        
        var num = parseFloat(input);
        return num.toFixed(2) + '%';
    };
});

app.filter('dateFormat', function() {
    return function(input) {
        if (!input) {
            return '';
        }
        
        var date = new Date(input);
        return date.toLocaleDateString('ja-JP');
    };
});

app.filter('datetimeFormat', function() {
    return function(input) {
        if (!input) {
            return '';
        }
        
        var date = new Date(input);
        return date.toLocaleString('ja-JP');
    };
}); 