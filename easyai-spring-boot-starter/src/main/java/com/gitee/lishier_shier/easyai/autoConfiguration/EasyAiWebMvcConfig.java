package com.gitee.lishier_shier.easyai.autoConfiguration;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.method.support.HandlerMethodReturnValueHandler;
import org.springframework.web.server.WebFilter;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitterReturnValueHandler;
import reactor.core.publisher.Flux;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 流式响应编码全局配置
 * 解决流式返回乱码问题，无需在接口注解中配置produces
 * @title: EasyAiWebMvcConfig
 * @Author LX
 * @Date: 2025/12/15 11:07
 * @Version 1.0
 */
@Configuration
@ConditionalOnClass({WebMvcConfigurer.class, Flux.class})
public class EasyAiWebMvcConfig implements WebMvcConfigurer {

    /**
     * 全局消息转换器配置
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 配置String转换器
        StringHttpMessageConverter stringConverter = new StringHttpMessageConverter(StandardCharsets.UTF_8);
        List<MediaType> mediaTypes = new ArrayList<>();
        mediaTypes.add(MediaType.TEXT_HTML);
        mediaTypes.add(MediaType.TEXT_PLAIN);
        mediaTypes.add(MediaType.APPLICATION_JSON);
        mediaTypes.add(MediaType.valueOf("text/event-stream;charset=UTF-8"));
        stringConverter.setSupportedMediaTypes(mediaTypes);
        converters.add(0, stringConverter);

        // 配置JSON转换器
        MappingJackson2HttpMessageConverter jsonConverter = new MappingJackson2HttpMessageConverter();
        jsonConverter.setDefaultCharset(StandardCharsets.UTF_8);
        converters.add(jsonConverter);
    }

    /**
     * 拦截器：强制设置响应头
     */
    @Bean
    public HandlerInterceptor responseEncodingInterceptor() {
        return new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
                // 强制设置响应编码和Content-Type
                response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                // 同时支持text/html和SSE类型
                String accept = request.getHeader("Accept");
                if (accept != null && accept.contains("text/event-stream")) {
                    response.setContentType("text/event-stream;charset=UTF-8");
                } else {
                    response.setContentType("text/html;charset=UTF-8");
                }
                // 禁用缓存
                response.setHeader("Cache-Control", "no-cache");
                response.setHeader("Pragma", "no-cache");
                response.setHeader("Expires", "0");
                return true;
            }

            @Override
            public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {}

            @Override
            public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {}
        };
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(responseEncodingInterceptor())
                .addPathPatterns("/**")
                .order(Ordered.HIGHEST_PRECEDENCE);
    }

    /**
     * WebFlux专属配置
     */
    @Configuration
    @ConditionalOnClass({WebFilter.class, Flux.class})
    public static class WebFluxResponseConfig {
        @Bean
        public WebFilter responseEncodingWebFilter() {
            return (exchange, chain) -> {
                ServerHttpResponse response = exchange.getResponse();
                MediaType mediaType = exchange.getRequest().getHeaders().getAccept().contains(MediaType.TEXT_EVENT_STREAM)
                        ? MediaType.valueOf("text/event-stream;charset=UTF-8")
                        : MediaType.valueOf("text/html;charset=UTF-8");
                response.getHeaders().setContentType(mediaType);
                response.getHeaders().setCacheControl(CacheControl.noCache().getHeaderValue());
                return chain.filter(exchange);
            };
        }
    }
}