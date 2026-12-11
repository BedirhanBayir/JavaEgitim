package com.egitim.finalprojesi.dto;

import com.egitim.finalprojesi.model.Product;

import java.math.BigDecimal;

// İstemciye dönen ürün: entity'nin kendisi değil. Kategorinin tamamı yerine id ve adı var,
// bu yüzden Product ↔ Category döngüsü (sonsuz JSON) oluşmuyor, Jackson anotasyonları gerekmiyor.
public class ProductResponse {

    private final Long id;
    private final String name;
    private final BigDecimal price;
    private final Long categoryId;
    private final String categoryName;

    public ProductResponse(Product product) {
        this.id = product.getId();
        this.name = product.getName();
        this.price = product.getPrice();
        this.categoryId = product.getCategory().getId();
        this.categoryName = product.getCategory().getName();
    }

    public Long getId()            { return id; }
    public String getName()        { return name; }
    public BigDecimal getPrice()   { return price; }
    public Long getCategoryId()    { return categoryId; }
    public String getCategoryName() { return categoryName; }
}
