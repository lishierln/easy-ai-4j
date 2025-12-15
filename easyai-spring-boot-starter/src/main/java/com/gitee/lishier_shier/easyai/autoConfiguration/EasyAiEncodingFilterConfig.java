package com.gitee.lishier_shier.easyai.autoConfiguration;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.filter.CharacterEncodingFilter;

/**
 * 全局字符编码过滤器
 * @title: EasyAiEncodingFilterConfig
 * @Author LX
 * @Date: 2025/12/15 11:19
 * @Version 1.0
 */
@Configuration
public class EasyAiEncodingFilterConfig {

    @Bean
    public FilterRegistrationBean<CharacterEncodingFilter> encodingFilter() {
        CharacterEncodingFilter filter = new CharacterEncodingFilter();
        // 强制请求编码为UTF-8
        filter.setEncoding("UTF-8");
        // 强制响应编码为UTF-8
        filter.setForceEncoding(true);
        FilterRegistrationBean<CharacterEncodingFilter> registrationBean = new FilterRegistrationBean<>(filter);
        // 设置最高优先级，确保最先执行
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        // 拦截所有请求
        registrationBean.addUrlPatterns("/*");
        return registrationBean;
    }
}