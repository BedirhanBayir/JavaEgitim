package com.egitim.finalprojesi.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

// Bütün hata cevaplarının ortak şekli:
// {"timestamp": "...", "status": 404, "message": "Product 99 bulunamadı.", "path": "/api/products/99"}
// Validasyon hatalarında ek olarak "errors": {"name": "Ürün adı boş olamaz."} da geliyor;
// diğer hatalarda bu alan hiç yazılmıyor (@JsonInclude).
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private final LocalDateTime timestamp = LocalDateTime.now();
    private final int status;
    private final String message;
    private final String path;
    private final Map<String, String> errors;

    public ErrorResponse(int status, String message, String path) {
        this(status, message, path, null);
    }

    public ErrorResponse(int status, String message, String path, Map<String, String> errors) {
        this.status = status;
        this.message = message;
        this.path = path;
        this.errors = errors;
    }

    public LocalDateTime getTimestamp()  { return timestamp; }
    public int getStatus()               { return status; }
    public String getMessage()           { return message; }
    public String getPath()              { return path; }
    public Map<String, String> getErrors() { return errors; }
}
