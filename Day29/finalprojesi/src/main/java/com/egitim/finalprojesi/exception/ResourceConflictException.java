package com.egitim.finalprojesi.exception;

// İstek geçerli ama sistemin mevcut durumuyla çakışıyor → 409 Conflict.
// Örnek: aynı isimde kategori zaten var, içinde ürün olan kategori silinmek isteniyor.
public class ResourceConflictException extends RuntimeException {

    public ResourceConflictException(String message) {
        super(message);
    }
}
