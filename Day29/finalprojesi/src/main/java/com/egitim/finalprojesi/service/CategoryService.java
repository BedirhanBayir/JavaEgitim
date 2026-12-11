package com.egitim.finalprojesi.service;

import com.egitim.finalprojesi.dto.CategoryDetailResponse;
import com.egitim.finalprojesi.dto.CategoryRequest;
import com.egitim.finalprojesi.dto.CategoryResponse;
import com.egitim.finalprojesi.exception.ResourceConflictException;
import com.egitim.finalprojesi.exception.ResourceNotFoundException;
import com.egitim.finalprojesi.model.Category;
import com.egitim.finalprojesi.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Sınıf seviyesinde readOnly: okuma metotları salt-okunur transaction'da çalışıyor.
// Veri değiştiren metotlarda @Transactional bunu geçersiz kılıyor.
// Transaction açık olduğu için lazy yüklenen ürünler (getProducts) DTO'ya çevrilirken okunabiliyor.
@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream()
                .map(CategoryResponse::new)
                .toList();
    }

    // Kategori + ürünleri
    public CategoryDetailResponse getById(Long id) {
        return new CategoryDetailResponse(findCategory(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new ResourceConflictException("'" + request.getName().trim() + "' adında bir kategori zaten var.");
        }
        Category category = new Category(request.getName().trim(), request.getDescription());
        return new CategoryResponse(categoryRepository.save(category));
    }

    // İçinde ürün olan kategori silinmez: ürünler kategorisiz kalamaz (category_id zorunlu)
    // ve ürünleri sessizce silmek de tehlikeli. Önce ürünler silinmeli ya da taşınmalı.
    @Transactional
    public void delete(Long id) {
        Category category = findCategory(id);
        int productCount = category.getProducts().size();
        if (productCount > 0) {
            throw new ResourceConflictException(
                    "Kategori silinemez: içinde " + productCount + " ürün var. Önce ürünleri silin veya başka kategoriye taşıyın.");
        }
        categoryRepository.delete(category);
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }
}
