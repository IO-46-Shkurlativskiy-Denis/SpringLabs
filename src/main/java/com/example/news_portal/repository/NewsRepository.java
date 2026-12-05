package com.example.news_portal.repository;

import com.example.news_portal.model.News;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class NewsRepository {

    private final Map<Long, News> store = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    public NewsRepository() {
        // Початкові дані (Stub)
        save(new News(null, "Дистанційку знову продовжили", "Офіційно 'змішаний' семестр буде проведений повністю дистанційно", "КПІ", LocalDate.now().minusDays(2)));
        save(new News(null, "Дженсен Хуанг повернувся на посаду CEO Nvidia", "Китай вже вислав до нього гарем із шпигунок.", "Технології", LocalDate.now().minusDays(1)));
        save(new News(null, "Студент пише 'консістенсі' у FICE talk вже 140 днів", "Краще б він так лаби по Spring писав.", "КПІ", LocalDate.now()));
        save(new News(null, "Ціна долара знову піднялась", "Вже 45,28 грн", "Економіка", LocalDate.now()));
    }

    public List<News> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<News> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }

    public boolean existsById(Long id) {
        return store.containsKey(id);
    }

    public News save(News news) {
        if (news.getId() == null) {
            news.setId(idSeq.getAndIncrement());
        }
        if (news.getDate() == null) {
            news.setDate(LocalDate.now());
        }
        store.put(news.getId(), news);
        return news;
    }
}