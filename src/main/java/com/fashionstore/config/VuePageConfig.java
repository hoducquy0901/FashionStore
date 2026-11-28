package com.fashionstore.config;

import com.fashionstore.web.VuePageInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class VuePageConfig implements WebMvcConfigurer {

    private final VuePageInterceptor vuePageInterceptor;

    public VuePageConfig(VuePageInterceptor vuePageInterceptor) {
        this.vuePageInterceptor = vuePageInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(vuePageInterceptor).addPathPatterns("/**");
    }
}
