package com.fkl.tasklet.common.utils;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class SpringContextUtil implements ApplicationContextAware {
    private static ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        SpringContextUtil.context = applicationContext;
    }

    public static <T> T getBean(Class<T> clazz) {
        return context.getBean(clazz);
    }

    // 获取配置属性（支持占位符）
    public static String getProperty(String key) {
        return context.getEnvironment().getProperty(key);
    }

    // 获取带默认值的配置
    public static String getProperty(String key, String defaultValue) {
        return context.getEnvironment().getProperty(key, defaultValue);
    }


    // 获取任意类型（推荐通用方法）
    public static <T> T getProperty(String key, Class<T> targetType) {
        return context.getEnvironment().getProperty(key, targetType);
    }

    // 获取带默认值的任意类型
    public static <T> T getProperty(String key, T defaultValue, Class<T> targetType) {
        return context.getEnvironment().getProperty(key, targetType, defaultValue);
    }
}