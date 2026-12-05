package com.example.news_portal.service;

import com.example.news_portal.dto.PagedNewsResponse;
import com.example.news_portal.model.News;
import com.example.news_portal.repository.NewsRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class NewsApiService {

    private final NewsRepository repository;
    private final ObjectMapper objectMapper;

    public NewsApiService(NewsRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    public PagedNewsResponse getNews(String category, String keyword, LocalDate fromDate, LocalDate toDate, int page, int size) {
        List<News> filtered = repository.findAll().stream()
                .sorted(Comparator.comparing(News::getId))
                .filter(n -> category == null || category.isBlank() || n.getCategory().equalsIgnoreCase(category.trim()))
                .filter(n -> keyword == null || keyword.isBlank()
                        || n.getTitle().toLowerCase().contains(keyword.trim().toLowerCase())
                        || n.getContent().toLowerCase().contains(keyword.trim().toLowerCase()))
                .filter(n -> fromDate == null || (n.getDate() != null && !n.getDate().isBefore(fromDate)))
                .filter(n -> toDate == null || (n.getDate() != null && !n.getDate().isAfter(toDate)))
                .collect(Collectors.toList());

        long totalElements = filtered.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
        int fromIndex = Math.min(page * size, filtered.size());
        int toIndex = Math.min(fromIndex + size, filtered.size());

        List<News> pageContent = filtered.subList(fromIndex, toIndex);
        return new PagedNewsResponse(pageContent, page, size, totalElements, totalPages);
    }

    public Optional<News> getById(Long id) {
        return repository.findById(id);
    }

    public News create(News news) {
        News toSave = new News(
                null,
                news.getTitle(),
                news.getContent(),
                news.getCategory(),
                news.getDate() != null ? news.getDate() : LocalDate.now()
        );
        return repository.save(toSave);
    }

    public Optional<News> replace(Long id, News updated) {
        if (!repository.existsById(id)) {
            return Optional.empty();
        }
        News entity = new News(
                id,
                updated.getTitle(),
                updated.getContent(),
                updated.getCategory(),
                updated.getDate() != null ? updated.getDate() : LocalDate.now()
        );
        return Optional.of(repository.save(entity));
    }

    // RFC 7386: JSON Merge Patch
    public Optional<News> mergePatch(Long id, JsonNode mergePatchNode) {
        Optional<News> existingOpt = repository.findById(id);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }
        if (!mergePatchNode.isObject()) {
            throw new IllegalArgumentException("JSON Merge Patch (RFC 7386) повинен бути JSON-об'єктом");
        }

        ObjectNode target = objectMapper.valueToTree(existingOpt.get());
        ObjectNode patchObj = (ObjectNode) mergePatchNode;

        patchObj.fieldNames().forEachRemaining(fieldName -> {
            if (!"id".equals(fieldName)) {
                JsonNode value = patchObj.get(fieldName);
                if (value.isNull()) {
                    target.remove(fieldName);
                } else {
                    target.set(fieldName, value);
                }
            }
        });

        try {
            News patched = objectMapper.treeToValue(target, News.class);
            patched.setId(id);
            return Optional.of(repository.save(patched));
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Некоректні значення полів у JSON Merge Patch: ");
        }
    }

    // RFC 6902: JSON Patch (масив операцій op, path, value)
    public Optional<News> jsonPatch(Long id, JsonNode patchOperations) {
        Optional<News> existingOpt = repository.findById(id);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }
        if (!patchOperations.isArray()) {
            throw new IllegalArgumentException("JSON Patch (RFC 6902) повинен бути масивом операцій");
        }

        ObjectNode target = objectMapper.valueToTree(existingOpt.get());

        for (JsonNode opNode : patchOperations) {
            String op = opNode.path("op").asText("");
            String path = opNode.path("path").asText("");
            String field = path.startsWith("/") ? path.substring(1) : path;

            if ("id".equals(field)) {
                throw new IllegalArgumentException("Зміна поля 'id' заборонена");
            }

            switch (op) {
                case "replace":
                case "add":
                    if (!opNode.has("value")) {
                        throw new IllegalArgumentException("Операція '" + op + "' вимагає поле 'value'");
                    }
                    target.set(field, opNode.get("value"));
                    break;
                case "remove":
                    target.remove(field);
                    break;
                default:
                    throw new IllegalArgumentException("Непідтримувана операція JSON Patch: " + op);
            }
        }

        try {
            News patched = objectMapper.treeToValue(target, News.class);
            patched.setId(id);
            return Optional.of(repository.save(patched));
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Некоректні значення полів після застосування JSON Patch", e);
        }
    }

    public boolean delete(Long id) {
        return repository.deleteById(id);
    }
}