package com.example.news_portal.config;

import com.example.news_portal.service.NewsFormatter;
import com.example.news_portal.service.RequestTracker;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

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
}