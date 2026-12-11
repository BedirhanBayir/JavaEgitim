package com.egitim.finalprojesi.service;

import com.egitim.finalprojesi.dto.ProductRequest;
import com.egitim.finalprojesi.dto.ProductResponse;
import com.egitim.finalprojesi.exception.ResourceNotFoundException;
import com.egitim.finalprojesi.model.Category;
import com.egitim.finalprojesi.model.Product;
import com.egitim.finalprojesi.repository.CategoryRepository;
import com.egitim.finalprojesi.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<ProductResponse> getAll() {
        return productRepository.findAll().stream()
                .map(ProductResponse::new)
                .toList();
    }

    public ProductResponse getById(Long id) {
        return new ProductResponse(findProduct(id));
    }

    // Olmayan kategori için boş liste değil 404: istemci yanlış bir id gönderdiğini anlasın
    public List<ProductResponse> getByCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category", categoryId);
        }
        return productRepository.findByCategory_Id(categoryId).stream()
                .map(ProductResponse::new)
                .toList();
    }

    public List<ProductResponse> search(String name) {
        return productRepository.findByNameContainingIgnoreCase(name.trim()).stream()
                .map(ProductResponse::new)
                .toList();
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Category category = findCategory(request.getCategoryId());
        Product product = new Product(request.getName().trim(), request.getPrice(), category);
        return new ProductResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findProduct(id);
        product.setName(request.getName().trim());
        product.setPrice(request.getPrice());
        product.setCategory(findCategory(request.getCategoryId()));   // ürün başka kategoriye taşınabiliyor
        return new ProductResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        productRepository.delete(findProduct(id));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }
}
