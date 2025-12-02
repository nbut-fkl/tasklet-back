package com.fkl.tasklet.auth.interfaces.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
                    StpUtil.checkLogin();
                })).addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/user/login",
                        "/auth/organization/create",
                        "/websocket/job/handle/**",
                        "/job/register/handle",
                        "/job/register/unregister",
                        "/job/handler/callback",
                        "/job/handler/step/callback",
                        "/job/handler/notice",
                        "/tasklet/local/storage/**"
                        );
    }
}