package com.example.vault.support;

import com.example.vault.web.AuthInterceptor;
import com.example.vault.web.CsrfInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartResolver;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

/**
 * Web configuration for tests. It is the same as WebConfig (same controllers, same interceptors) except for the view
 * resolver: Tiles needs a real servlet container, so tests use a simple resolver and only check the view NAME.
 */
@Configuration
@EnableWebMvc
@ComponentScan("com.example.vault.web")
public class TestWebConfig implements WebMvcConfigurer {

    @Bean
    public ViewResolver viewResolver() {
        InternalResourceViewResolver r = new InternalResourceViewResolver();
        r.setPrefix("/views/");
        r.setSuffix(".jsp");
        return r;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new CsrfInterceptor()).excludePathPatterns("/static/**");
        registry.addInterceptor(new AuthInterceptor()).excludePathPatterns("/login", "/setup", "/static/**");
    }

    @Bean
    public MultipartResolver multipartResolver() {
        return new StandardServletMultipartResolver();
    }
}
