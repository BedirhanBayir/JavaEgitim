package com.egitim.finalprojesi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Aynı isimde iki kategori olmasın (service'te kontrol var, bu da veritabanı seviyesinde son savunma)
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    private String description;

    // Foreign key (category_id) products tablosunda; ilişkinin sahibi Product.category.
    // cascade YOK: kategoriyi silmek ürünleri sessizce silmesin (silme kuralı CategoryService'te).
    @OneToMany(mappedBy = "category")
    private List<Product> products = new ArrayList<>();

    public Category() {}

    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Long getId()                { return id; }
    public String getName()            { return name; }
    public String getDescription()     { return description; }
    public List<Product> getProducts() { return products; }

    public void setName(String name)               { this.name = name; }
    public void setDescription(String description) { this.description = description; }
}
