package com.del.app.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static com.del.app.constants.SecurityMsgConstants.*;

public class CorsConfiguration {
    @Bean
    public WebMvcConfigurer corsConfig() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedMethods(GET_REQUEST, POST_REQUEST, PUT_REQUEST, DELETE_REQUEST)
                        .allowedHeaders("*").allowedOriginPatterns("*")
                        .allowCredentials(true);
            }
        };
    }

}
