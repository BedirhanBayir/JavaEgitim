package com.egitim.finalprojesi.exception;

// "Aranan kayıt yok" → GlobalExceptionHandler 404'e çeviriyor.
// RuntimeException (unchecked): her metoda "throws" yazmak gerekmiyor, @Transactional da rollback yapıyor.
public class ResourceNotFoundException extends RuntimeException {

    // new ResourceNotFoundException("Product", 1L) → "Product 1 bulunamadı."
    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " " + id + " bulunamadı.");
    }
}
