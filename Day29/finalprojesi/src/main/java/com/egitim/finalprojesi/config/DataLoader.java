package com.egitim.finalprojesi.config;

import com.egitim.finalprojesi.model.Category;
import com.egitim.finalprojesi.model.Product;
import com.egitim.finalprojesi.repository.CategoryRepository;
import com.egitim.finalprojesi.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

// Uygulama açılınca bir kez çalışıyor; Postman'de hemen denemek için örnek veri ekliyor.
// Sadece veritabanı BOŞSA ekliyor, MySQL'de veri kalıcı olduğu için tekrar tekrar eklenmesin.
@Component
public class DataLoader implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DataLoader(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0 || productRepository.count() > 0) {
            return;
        }

        Category elektronik = categoryRepository.save(new Category("Elektronik", "Bilgisayar, telefon ve aksesuarlar"));
        Category kirtasiye  = categoryRepository.save(new Category("Kırtasiye", "Okul ve ofis malzemeleri"));
        categoryRepository.save(new Category("Kitap", "Roman, ders kitabı"));   // içi boş: silme (204) testi için

        productRepository.saveAll(List.of(
                new Product("Laptop",   new BigDecimal("15000.00"), elektronik),
                new Product("Fare",     new BigDecimal("250.00"),   elektronik),
                new Product("Kulaklık", new BigDecimal("1200.00"),  elektronik),
                new Product("Kalem",    new BigDecimal("10.00"),    kirtasiye),
                new Product("Defter",   new BigDecimal("25.00"),    kirtasiye)
        ));
    }
}
