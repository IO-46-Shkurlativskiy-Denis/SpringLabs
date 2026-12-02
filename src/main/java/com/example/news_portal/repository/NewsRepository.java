package com.example.news_portal.repository;

import com.example.news_portal.model.News;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class NewsRepository {

    private final List<News> storage = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public NewsRepository() {
        // Початкові дані (Stub)
        save(new News(null, "Дистанційку знову продовжили", "Офіційно 'змішаний' семестр буде проведений повністю дистанційно", "КПІ", LocalDate.now().minusDays(2)));
        save(new News(null, "Дженсен Хуанг повернувся на посаду CEO Nvidia", "Китай вже вислав до нього гарем із шпигунок.", "Технології", LocalDate.now().minusDays(1)));
        save(new News(null, "Студент пише 'консістенсі' у FICE talk вже 140 днів", "Краще б він так лаби по Spring писав.", "КПІ", LocalDate.now()));
        save(new News(null, "Ціна долара знову піднялась", "Вже 45,28 грн", "Економіка", LocalDate.now()));
    }

    public List<News> findAll() {
        return new ArrayList<>(storage);
    }

    public List<News> findByCategory(String category) {
        return storage.stream()
                .filter(n -> n.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public List<News> searchByKeyword(String keyword) {
        String lower = keyword.toLowerCase();
        return storage.stream()
                .filter(n -> n.getTitle().toLowerCase().contains(lower)
                        || n.getContent().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public void save(News news) {
        if (news.getId() == null) {
            news.setId(idGenerator.getAndIncrement());
        }
        if (news.getDate() == null) {
            news.setDate(LocalDate.now());
        }
        storage.add(news);
    }

    public List<String> findAllCategories() {
        return storage.stream()
                .map(News::getCategory)
                .distinct()
                .collect(Collectors.toList());
    }
}