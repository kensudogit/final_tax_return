app.factory('AuthInterceptor', ['$q', '$location', '$cookies', function($q, $location, $cookies) {
    return {
        request: function(config) {
            var token = $cookies.get('authToken');
            if (token) {
                config.headers.Authorization = 'Bearer ' + token;
            }
            return config;
        },
        
        response: function(response) {
            return response;
        },
        
        responseError: function(rejection) {
            if (rejection.status === 401) {
                $cookies.remove('authToken');
                $location.path('/login');
            }
            return $q.reject(rejection);
        }
    };
}]); 