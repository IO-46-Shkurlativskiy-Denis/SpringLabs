package com.example.news_portal.config;

import com.example.news_portal.service.NewsFormatter;
import com.example.news_portal.service.RequestTracker;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class AppConfig {

    //Singleton
    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
    public NewsFormatter newsFormatter() {
        return new NewsFormatter();
    }

    //Prototype
    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public RequestTracker requestTracker() {
        return new RequestTracker();
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}