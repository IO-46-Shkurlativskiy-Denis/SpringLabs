package com.example.news_portal.controller;

import com.example.news_portal.dto.ApiErrorResponse;
import com.example.news_portal.dto.PagedNewsResponse;
import com.example.news_portal.model.News;
import com.example.news_portal.service.NewsApiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/news")
@Tag(name = "Новини (News REST API)", description = "Операції керування новинами: CRUD, фільтрація," +
        " пагінація та часткове оновлення (RFC 7386 / RFC 6902)")
public class NewsRestController {

    private final NewsApiService newsApiService;
    private final ObjectMapper objectMapper;

    public NewsRestController(NewsApiService newsApiService) {
        this.newsApiService = newsApiService;
        this.objectMapper = new ObjectMapper();
    }

    @GetMapping
    @Operation(
            summary = "Отримати список новин з фільтрацією та пагінацією",
            description = "Повертає пагінований список новин. Підтримує фільтрацію за категорією, " +
                    "ключовим словом у заголовку/тексті та діапазоном дат публікації."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список новин успішно сформовано",
                    content = @Content(schema = @Schema(implementation = PagedNewsResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некоректні параметри фільтрації або пагінації",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<?> getNews(
            @Parameter(description = "Фільтр за категорією новини", example = "КПІ")
            @RequestParam(required = false) String category,
            @Parameter(description = "Ключове слово для пошуку в заголовку або тексті", example = "консістенсі")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "Початкова дата публікації (YYYY-MM-DD)", example = "2026-12-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @Parameter(description = "Кінцева дата публікації (YYYY-MM-DD)", example = "2026-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @Parameter(description = "Номер сторінки (починаючи з 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Кількість елементів на сторінці (1..100)", example = "5")
            @RequestParam(defaultValue = "5") int size) {
        if (page < 0 || size < 1 || size > 100) {
            return ResponseEntity.badRequest().body(
                    new ApiErrorResponse(400, "Bad Request", "Параметр 'page' має бути >= 0, " +
                            "а 'size' — у межах від 1 до 100")
            );
        }
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            return ResponseEntity.badRequest().body(
                    new ApiErrorResponse(400, "Bad Request",
                            "Параметр 'fromDate' не може бути пізнішим за 'toDate'")
            );
        }
        PagedNewsResponse response = newsApiService.getNews(category, keyword, fromDate, toDate, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Отримати новину за ідентифікатором",
            description = "Повертає повну інформацію про конкретну новину за її числовим ідентифікатором."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Новину знайдено",
                    content = @Content(schema = @Schema(implementation = News.class))),
            @ApiResponse(responseCode = "404", description = "Новину з указаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<?> getNewsById(
            @Parameter(description = "Ідентифікатор новини", example = "1", required = true)
            @PathVariable Long id) {

        return newsApiService.getById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiErrorResponse(404, "Not Found", "Новину з id=" + id + " не знайдено")));
    }

    @PostMapping
    @Operation(
            summary = "Створити нову новину",
            description = "Створює новий запис новини (сценарій адміністратора). Якщо дата не передана, автоматично встановлюється поточна дата."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Новину успішно створено",
                    content = @Content(schema = @Schema(implementation = News.class))),
            @ApiResponse(responseCode = "400", description = "Помилка валідації вхідних даних новини",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<?> createNews(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Дані нової новини",
                    required = true,
                    content = @Content(schema = @Schema(implementation = News.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "title": "Скульптури на поляні",
                                      "content": "На поляні поставили якісь скульптури",
                                      "category": "КПІ",
                                      "date": "2026-12-04"
                                    }
                                    """))
            )
            @RequestBody News news) {

        if (news.getTitle() == null || news.getTitle().isBlank()
                || news.getContent() == null || news.getContent().isBlank()
                || news.getCategory() == null || news.getCategory().isBlank()) {
            return ResponseEntity.badRequest().body(
                    new ApiErrorResponse(400, "Bad Request", "Поля 'title', 'content' та 'category' є обов'язковими")
            );
        }

        News created = newsApiService.create(news);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Повністю оновити новину (PUT)",
            description = "Замінює всі основні поля існуючої новини за вказаним ідентифікатором."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Новину успішно оновлено",
                    content = @Content(schema = @Schema(implementation = News.class))),
            @ApiResponse(responseCode = "400", description = "Некоректні дані для оновлення",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Новину з указаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<?> updateNews(
            @Parameter(description = "Ідентифікатор новини", example = "1", required = true)
            @PathVariable Long id,
            @RequestBody News updated) {

        if (updated.getTitle() == null || updated.getTitle().isBlank()
                || updated.getContent() == null || updated.getContent().isBlank()
                || updated.getCategory() == null || updated.getCategory().isBlank()) {
            return ResponseEntity.badRequest().body(
                    new ApiErrorResponse(400, "Bad Request", "Поля 'title', 'content' та 'category' не можуть бути порожніми")
            );
        }

        return newsApiService.replace(id, updated)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiErrorResponse(404, "Not Found", "Новину з id=" + id + " не знайдено")));
    }

    @PatchMapping(path = "/{id}", consumes = "application/merge-patch+json")
    @Operation(
            summary = "Частково оновити новину за RFC 7386 (JSON Merge Patch)",
            description = "Виконує часткове оновлення ресурсу згідно зі стандартом RFC 7386 (Content-Type: application/merge-patch+json). Передані поля оновлюються, інші залишаються без змін."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Часткове оновлення за RFC 7386 виконано успішно",
                    content = @Content(schema = @Schema(implementation = News.class))),
            @ApiResponse(responseCode = "400", description = "Некоректний формат JSON Merge Patch або невалідні значення полів",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Новину з указаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<?> mergePatchNews(
            @Parameter(description = "Ідентифікатор новини", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "JSON Merge Patch об'єкт (RFC 7386)",
                    required = true,
                    content = @Content(mediaType = "application/merge-patch+json",
                            examples = @ExampleObject(value = """
                                    {
                                      "title": "Оновлений заголовок новини",
                                      "category": "Економіка"
                                    }
                                    """))
            )
            @RequestBody String rawBody) {

        try {
            JsonNode mergePatch = objectMapper.readTree(rawBody);
            return newsApiService.mergePatch(id, mergePatch)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(new ApiErrorResponse(404, "Not Found", "Новину з id=" + id + " не знайдено")));
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
            return ResponseEntity.badRequest().body(new ApiErrorResponse(400, "Bad Request", ex.getMessage()));
        }
    }

    @PatchMapping(path = "/{id}", consumes = "application/json-patch+json")
    @Operation(
            summary = "Частково оновити новину за RFC 6902 (JSON Patch)",
            description = "Виконує послідовність операцій часткового оновлення згідно зі стандартом RFC 6902 (Content-Type: application/json-patch+json): replace, add, remove."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Часткове оновлення за RFC 6902 виконано успішно",
                    content = @Content(schema = @Schema(implementation = News.class))),
            @ApiResponse(responseCode = "400", description = "Некоректна операція або шлях JSON Patch",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Новину з указаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<?> jsonPatchNews(
            @Parameter(description = "Ідентифікатор новини", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Масив операцій JSON Patch (RFC 6902)",
                    required = true,
                    content = @Content(mediaType = "application/json-patch+json",
                            examples = @ExampleObject(value = """
                                    [
                                      { "op": "replace", "path": "/title", "value": "Новий заголовок через RFC 6902" },
                                      { "op": "replace", "path": "/category", "value": "Технології" }
                                    ]
                                    """))
            )
            @RequestBody String rawBody) {

        try {
            JsonNode patchOperations = objectMapper.readTree(rawBody);
            return newsApiService.jsonPatch(id, patchOperations)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(new ApiErrorResponse(404, "Not Found", "Новину з id=" + id + " не знайдено")));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(new ApiErrorResponse(400, "Bad Request", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Видалити новину",
            description = "Видаляє новину за вказаним ідентифікатором. При успішному видаленні повертає 204 No Content."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Новину успішно видалено"),
            @ApiResponse(responseCode = "404", description = "Новину з указаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<?> deleteNews(
            @Parameter(description = "Ідентифікатор новини", example = "1", required = true)
            @PathVariable Long id) {

        if (newsApiService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorResponse(404, "Not Found", "Новину з id=" + id + " не знайдено"));
    }
}