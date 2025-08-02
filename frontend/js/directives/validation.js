app.directive('emailValidation', function() {
    return {
        require: 'ngModel',
        link: function(scope, element, attrs, ngModel) {
            ngModel.$validators.email = function(value) {
                if (!value) return true;
                var emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
                return emailRegex.test(value);
            };
        }
    };
});

app.directive('passwordStrength', function() {
    return {
        require: 'ngModel',
        link: function(scope, element, attrs, ngModel) {
            ngModel.$validators.passwordStrength = function(value) {
                if (!value) return true;
                
                var hasUpperCase = /[A-Z]/.test(value);
                var hasLowerCase = /[a-z]/.test(value);
                var hasNumbers = /\d/.test(value);
                var hasSpecialChar = /[!@#$%^&*(),.?":{}|<>]/.test(value);
                var isLongEnough = value.length >= 8;
                
                return hasUpperCase && hasLowerCase && hasNumbers && hasSpecialChar && isLongEnough;
            };
        }
    };
});

app.directive('numberOnly', function() {
    return {
        require: 'ngModel',
        link: function(scope, element, attrs, ngModel) {
            ngModel.$parsers.push(function(value) {
                if (value === undefined) return '';
                var transformedInput = value.replace(/[^0-9]/g, '');
                if (transformedInput !== value) {
                    ngModel.$setViewValue(transformedInput);
                    ngModel.$render();
                }
                return transformedInput;
            });
        }
    };
});

app.directive('currencyInput', function() {
    return {
        require: 'ngModel',
        link: function(scope, element, attrs, ngModel) {
            ngModel.$parsers.push(function(value) {
                if (value === undefined) return 0;
                var transformedInput = value.replace(/[^0-9]/g, '');
                return parseInt(transformedInput) || 0;
            });
            
            ngModel.$formatters.push(function(value) {
                if (value === undefined || value === null) return '';
                return value.toLocaleString('ja-JP');
            });
        }
    };
});

app.directive('dateValidation', function() {
    return {
        require: 'ngModel',
        link: function(scope, element, attrs, ngModel) {
            ngModel.$validators.dateValidation = function(value) {
                if (!value) return true;
                var date = new Date(value);
                return !isNaN(date.getTime());
            };
        }
    };
}); 