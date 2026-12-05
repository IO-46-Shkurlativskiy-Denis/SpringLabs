package com.example.news_portal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Формат відповіді при помилці API")
public class ApiErrorResponse {

    @Schema(description = "HTTP-код статусу", example = "404")
    private int status;

    @Schema(description = "Коротке повідомлення про помилку", example = "Not Found")
    private String error;

    @Schema(description = "Детальний опис причини помилки", example = "Новину з id=99 не знайдено")
    private String message;

    @Schema(description = "Час виникнення помилки")
    private Instant timestamp;

    public ApiErrorResponse(int status, String error, String message) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = Instant.now();
    }

    public int getStatus() {
        return status;
    }
    public String getError() {
        return error;
    }
    public String getMessage() {
        return message;
    }
    public Instant getTimestamp() {
        return timestamp;
    }
}