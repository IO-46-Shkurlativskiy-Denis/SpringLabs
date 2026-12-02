package com.example.news_portal.service;

import com.example.news_portal.model.News;
import java.time.format.DateTimeFormatter;

public class NewsFormatter {
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public String formatHeader(News news) {
        return String.format("[%s] %s (%s)",
                news.getCategory().toUpperCase(),
                news.getTitle(),
                news.getDate().format(formatter));
    }
}