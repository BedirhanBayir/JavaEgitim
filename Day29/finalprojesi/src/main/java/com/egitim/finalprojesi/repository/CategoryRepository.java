package com.egitim.finalprojesi.repository;

import com.egitim.finalprojesi.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // select count(...) > 0 from categories where upper(name) = upper(?)
    boolean existsByNameIgnoreCase(String name);
}
