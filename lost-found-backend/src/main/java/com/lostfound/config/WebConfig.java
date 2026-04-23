package com.lostfound.config;

import com.lostfound.interceptor.AuthInterceptor;
import com.lostfound.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Value("${file.upload-path}")
    private String uploadPath;
    
    @Resource
    private LoginInterceptor loginInterceptor;
    
    @Resource
    private AuthInterceptor authInterceptor;
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadPath + "upload/");
    }
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/user/login",
                        "/user/register",
                        "/lost/page",
                        "/lost/{id}",
                        "/lost/trend",
                        "/lost/category",
                        "/found/page",
                        "/found/{id}",
                        "/found/trend",
                        "/found/category",
                        "/notice/page",
                        "/notice/{id}",
                        "/category/list",
                        "/stats/dashboard",
                        "/stats/trend",
                        "/stats/category",
                        "/upload/**",
                        "/file/**"
                );
        
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**");
    }
}
