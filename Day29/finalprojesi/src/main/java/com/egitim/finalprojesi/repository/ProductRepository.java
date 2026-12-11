package com.egitim.finalprojesi.repository;

import com.egitim.finalprojesi.model.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// @EntityGraph(attributePaths = "category"): ürünlerle birlikte kategorileri de TEK sorguda
// (join ile) getiriyor. Yazmasaydım kategoriler LAZY olduğu için, her ürünün kategorisi
// DTO'ya çevrilirken ayrı bir SELECT çalışırdı → N+1 problemi.
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Override
    @EntityGraph(attributePaths = "category")
    List<Product> findAll();

    // GET /api/products/category/{catId}  → ... where category_id = ?
    @EntityGraph(attributePaths = "category")
    List<Product> findByCategory_Id(Long categoryId);

    // GET /api/products/search?name=xxx   → ... where upper(name) like upper('%xxx%')
    @EntityGraph(attributePaths = "category")
    List<Product> findByNameContainingIgnoreCase(String name);
}
