package com.poly.lab6.config;

import com.poly.lab6.interceptor.AuthInterceptor;
import com.poly.lab6.interceptor.LogInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Autowired
    LogInterceptor logInterceptor;

    @Autowired
    AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Ghi log moi request (tru file tinh); dang ky truoc de van ghi duoc ca request bi chan
        registry.addInterceptor(logInterceptor)
                .order(1)
                .addPathPatterns("/**")
                .excludePathPatterns("/css/**", "/favicon.ico", "/error");

        // Bao ve cac duong dan quan tri; cac trang cong khai duoc loai ra
        registry.addInterceptor(authInterceptor)
                .order(2)
                .addPathPatterns("/**", "/admin/**", "/workshop/manage/**", "/registration/**", "/report/**")
                .excludePathPatterns("/auth/**", "/css/**", "/workshop/index", "/mail/**");
    }
}
