package com.example.news_portal.dto;

import com.example.news_portal.model.News;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Сторінка результатів вибірки новин з метаданими пагінації")
public class PagedNewsResponse {

    @Schema(description = "Список новин на поточній сторінці")
    private List<News> content;

    @Schema(description = "Номер поточної сторінки (починається з 0)", example = "0")
    private int page;

    @Schema(description = "Розмір сторінки (кількість елементів)", example = "5")
    private int size;

    @Schema(description = "Загальна кількість елементів після фільтрації", example = "12")
    private long totalElements;

    @Schema(description = "Загальна кількість сторінок", example = "3")
    private int totalPages;

    public PagedNewsResponse(List<News> content, int page, int size, long totalElements, int totalPages) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
    }

    public List<News> getContent() {
        return content;
    }
    public int getPage() {
        return page;
    }
    public int getSize() {
        return size;
    }
    public long getTotalElements() {
        return totalElements;
    }
    public int getTotalPages() {
        return totalPages;
    }
}