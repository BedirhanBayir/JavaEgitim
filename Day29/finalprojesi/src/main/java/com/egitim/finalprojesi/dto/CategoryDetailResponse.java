package com.egitim.finalprojesi.dto;

import com.egitim.finalprojesi.model.Category;

import java.util.List;

// GET /api/categories/{id} → {"id":1, "name":"Elektronik", "description":"...", "products":[...]}
public class CategoryDetailResponse extends CategoryResponse {

    private final List<ProductResponse> products;

    // Ürünlerin lazy yüklenmesi için bu constructor, açık bir transaction içinde çağrılmalı
    public CategoryDetailResponse(Category category) {
        super(category);
        this.products = category.getProducts().stream()
                .map(ProductResponse::new)
                .toList();
    }

    public List<ProductResponse> getProducts() { return products; }
}
