package io.dataease.config;


import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${geo.custom.rootpath:file:/opt/dataease/data/custom/}")
    private String geoPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Content-hashed frontend bundles; keep HTML and unhashed assets under the global no-cache policy.
        CacheControl longLived = CacheControl.maxAge(365, TimeUnit.DAYS).cachePublic();
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/")
                .setCacheControl(longLived);
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/")
                .setCacheControl(longLived);
        registry.addResourceHandler("/geo/**").addResourceLocations(geoPath);
    }
}
