package com.egitim.finalprojesi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    // Para için double yerine BigDecimal: 0.1 + 0.2 gibi yuvarlama hataları olmuyor.
    // MySQL'de decimal(10,2): toplam 10 hane, 2'si virgülden sonra.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    // LAZY: ürün okunurken kategori ancak gerçekten kullanılınca yükleniyor.
    // (@ManyToOne varsayılanı EAGER; liste sorgularında @EntityGraph ile tek sorguda getiriyoruz.)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public Product() {}

    public Product(String name, BigDecimal price, Category category) {
        this.name = name;
        this.price = price;
        this.category = category;
    }

    public Long getId()           { return id; }
    public String getName()       { return name; }
    public BigDecimal getPrice()  { return price; }
    public Category getCategory() { return category; }

    public void setName(String name)           { this.name = name; }
    public void setPrice(BigDecimal price)     { this.price = price; }
    public void setCategory(Category category) { this.category = category; }
}
