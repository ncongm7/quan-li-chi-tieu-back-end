package com.example.backendquanlichitieu;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.GsonHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // Xóa tất cả converter của Gson, để Spring Boot fallback sang Jackson
        converters.removeIf(c -> c instanceof GsonHttpMessageConverter);
    }
}
