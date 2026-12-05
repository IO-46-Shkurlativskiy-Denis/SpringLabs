package com.example.news_portal.model;

import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Сутність новини на сайті")
public class News {

    @Schema(description = "Унікальний ідентифікатор новини", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Заголовок новини", example = "Заголовок новини приклад", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Schema(description = "Повний текст новини", example = "Текст текст текст текст текст", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(description = "Категорія новини", example = "Приклад", requiredMode = Schema.RequiredMode.REQUIRED)
    private String category;

    @Schema(description = "Дата публікації (yyyy-mm-dd)", example = "2026-12-04", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate date;

    public News(){

    }

    public News(Long id, String title, String content, String category, LocalDate date) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.category = category;
        this.date = date;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }

    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        this.date = date;
    }
}