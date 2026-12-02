package com.example.news_portal.service;

import com.example.news_portal.model.News;
import com.example.news_portal.repository.NewsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class NewsService {

    // 1. Ін'єкція через конструктор
    private final NewsRepository newsRepository;

    // 2. Ін'єкція через сетер
    private NewsFormatter newsFormatter;

    // 3. Ін'єкція напряму у поле біна (@Autowired)
    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    public NewsService(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

    @Autowired
    public void setNewsFormatter(NewsFormatter newsFormatter) {
        this.newsFormatter = newsFormatter;
    }

    //перегляд усіх новин
    public List<News> getAllNews() {
        return newsRepository.findAll();
    }

    //перегляд новин вказаної категорії
    public List<News> getNewsByCategory(String category) {
        if (category == null || category.isBlank()) {
            return getAllNews();
        }
        return newsRepository.findByCategory(category);
    }

    //пошук новин за ключовими словами
    public List<News> searchNews(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllNews();
        }
        return newsRepository.searchByKeyword(keyword);
    }

    //створення новини
    public void createNews(String title, String content, String category) {
        News news = new News(null, title, content, category, LocalDate.now());
        newsRepository.save(news);
    }

    public List<String> getCategories() {
        return newsRepository.findAllCategories();
    }

    // Демонстрація роботи Singleton та Prototype бінів
    public String getBeansDiagnosticInfo() {
        // Singleton: повертає той самий об'єкт
        NewsFormatter formatter1 = applicationContext.getBean(NewsFormatter.class);
        NewsFormatter formatter2 = this.newsFormatter;
        boolean isSameSingleton = (formatter1 == formatter2);

        // Prototype: кожного разу повертає новий об'єкт з новим ID
        RequestTracker tracker1 = applicationContext.getBean(RequestTracker.class);
        RequestTracker tracker2 = applicationContext.getBean(RequestTracker.class);

        return String.format(
                "Singleton (NewsFormatter): однаковий екземпляр = %b (hash: %d) " +
                        "Prototype (RequestTracker): запит 1 ID = %s, запит 2 ID = %s (різні об'єкти: %b)",
                isSameSingleton,
                System.identityHashCode(formatter2),
                tracker1.getInstanceId(),
                tracker2.getInstanceId(),
                tracker1 != tracker2
        );
    }

    public String formatNewsTitle(News news) {
        return newsFormatter.formatHeader(news);
    }
}