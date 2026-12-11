package com.egitim.finalprojesi.dto;

import com.egitim.finalprojesi.model.Category;

// GET /api/categories → kategori listesi. Ürünler yok: her kategori için ürünleri çekmek N+1 sorgu olurdu.
// Ürünleriyle birlikte kategori için GET /api/categories/{id} → CategoryDetailResponse.
public class CategoryResponse {

    private final Long id;
    private final String name;
    private final String description;

    public CategoryResponse(Category category) {
        this.id = category.getId();
        this.name = category.getName();
        this.description = category.getDescription();
    }

    public Long getId()            { return id; }
    public String getName()        { return name; }
    public String getDescription() { return description; }
}
