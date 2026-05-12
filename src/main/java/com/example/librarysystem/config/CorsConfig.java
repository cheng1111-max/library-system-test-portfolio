package com.example.librarysystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 所有接口都生效
                .allowedOriginPatterns("*") // 允许所有来源（包括前端本地调试）
                .allowedMethods("GET", "POST", "PUT", "DELETE") // 允许所有请求方法
                .allowedHeaders("*")
                .allowCredentials(true) // 允许携带Cookie（登录时用得上）
                .maxAge(3600); // 预检请求缓存时间
    }
}