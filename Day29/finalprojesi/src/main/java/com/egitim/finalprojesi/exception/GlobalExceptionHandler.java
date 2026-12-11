package com.egitim.finalprojesi.exception;

import com.egitim.finalprojesi.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

// Tüm controller'lar için ortak hata yönetimi. Hepsi aynı ErrorResponse şeklinde cevap veriyor.
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404: kayıt bulunamadı
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return build(404, ex.getMessage(), request);
    }

    // 409: aynı isimde kategori var / içinde ürün olan kategori silinmek isteniyor
    @ExceptionHandler(ResourceConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(ResourceConflictException ex, HttpServletRequest request) {
        return build(409, ex.getMessage(), request);
    }

    // 409: service'teki kontrolden geçip veritabanında unique/foreign key kısıtına takılanlar
    // (örn. aynı isimde iki kategori aynı anda eklenirse)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Veritabanı kısıtı ihlali: {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(409, "İşlem veritabanı kısıtlarıyla çakışıyor (örn. aynı isimde kayıt zaten var).", request);
    }

    // 400: @Valid kuralları bozuldu → errors: {"name": "Ürün adı boş olamaz.", ...}
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        // Bir alan birden fazla kuralı bozabilir; mesajlar birleştiriliyor
        ex.getBindingResult().getFieldErrors().forEach(e ->
                errors.merge(e.getField(), e.getDefaultMessage(), (a, b) -> a + " " + b));
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(400, "Geçersiz istek: alanları kontrol edin.", request.getRequestURI(), errors));
    }

    // 400: bozuk JSON ya da yanlış tip ("price": "abc")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return build(400, "İstek gövdesi okunamadı. JSON formatını ve alan tiplerini kontrol edin.", request);
    }

    // 400: /api/products/abc gibi, id'ye sayı yerine yazı gelmesi
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return build(400, "'" + ex.getValue() + "' değeri '" + ex.getName() + "' parametresi için geçersiz.", request);
    }

    // Geri kalan her şey
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex, HttpServletRequest request) {
        // Spring'in kendi HTTP hataları (olmayan adres → 404, yanlış method → 405,
        // eksik @RequestParam → 400) kendi durum kodunu biliyor; onu koru.
        if (ex instanceof org.springframework.web.ErrorResponse springError) {
            return build(springError.getStatusCode().value(), springError.getBody().getDetail(), request);
        }
        // Gerçekten beklenmeyen hata: ayrıntı sadece log'a, istemciye iç bilgi sızmıyor
        log.error("Beklenmeyen hata: {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(500, "Beklenmeyen bir sunucu hatası oluştu.", request);
    }

    private ResponseEntity<ErrorResponse> build(int status, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ErrorResponse(status, message, request.getRequestURI()));
    }
}
