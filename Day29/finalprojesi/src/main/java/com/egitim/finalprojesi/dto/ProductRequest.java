package com.egitim.finalprojesi.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// POST ve PUT /api/products → {"name": "Laptop", "price": 15000, "categoryId": 1}
public class ProductRequest {

    @NotBlank(message = "Ürün adı boş olamaz.")
    @Size(min = 2, max = 100, message = "Ürün adı 2-100 karakter olmalıdır.")
    private String name;

    // BigDecimal: para için double'dan güvenli. @NotNull "fiyat hiç gönderilmedi" durumunu yakalıyor.
    @NotNull(message = "Fiyat zorunludur.")
    @DecimalMin(value = "0.0", message = "Fiyat negatif olamaz.")
    @Digits(integer = 8, fraction = 2, message = "Fiyat en fazla 8 basamaklı olmalı ve virgülden sonra en fazla 2 hane içermelidir.")
    private BigDecimal price;

    @NotNull(message = "Kategori (categoryId) zorunludur.")
    private Long categoryId;

    public ProductRequest() {}

    public String getName()       { return name; }
    public BigDecimal getPrice()  { return price; }
    public Long getCategoryId()   { return categoryId; }

    public void setName(String name)           { this.name = name; }
    public void setPrice(BigDecimal price)     { this.price = price; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
}
