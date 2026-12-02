package com.example.vault.config;

import com.example.vault.web.AuthInterceptor;
import com.example.vault.web.CsrfInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartResolver;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewResolverRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.tiles3.TilesConfigurer;
import org.springframework.web.servlet.view.tiles3.TilesViewResolver;

/** The "web" beans: controllers, Tiles, interceptors, static files and file uploads. */
@Configuration
@EnableWebMvc
@ComponentScan("com.example.vault.web")
public class WebConfig implements WebMvcConfigurer {

    /** Tells Tiles where the page definitions live. */
    @Bean
    public TilesConfigurer tilesConfigurer() {
        TilesConfigurer tiles = new TilesConfigurer();
        tiles.setDefinitions("/WEB-INF/tiles/tiles.xml");
        tiles.setCheckRefresh(true);
        return tiles;
    }

    /** A controller returns a view NAME such as "entries/list"; this turns it into a Tiles page. */
    @Override
    public void configureViewResolvers(ViewResolverRegistry registry) {
        registry.viewResolver(new TilesViewResolver());
    }

    /** Files under /static/ (CSS, JavaScript) are served as they are. */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**").addResourceLocations("/static/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 1st: CSRF check and token for every request that reaches Spring MVC.
        registry.addInterceptor(new CsrfInterceptor()).excludePathPatterns("/static/**");
        // 2nd: everything except the login/setup pages and static files needs a logged-in session.
        registry.addInterceptor(new AuthInterceptor())
                .excludePathPatterns("/login", "/setup", "/static/**");
    }

    /** Needed for the file upload on the Import page (see also <multipart-config> in web.xml). */
    @Bean
    public MultipartResolver multipartResolver() {
        return new StandardServletMultipartResolver();
    }
}
