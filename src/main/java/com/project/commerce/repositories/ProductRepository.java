package com.project.commerce.repositories;

import com.project.commerce.model.Category;
import com.project.commerce.model.Product;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long> {

    List<Product> findByCategoryOrderByPriceAsc(Category category);


    List<Product> findByProductNameContainingIgnoreCase(String keyword);

    Product findByProductName(@Size(min = 5) @NotBlank String productName);
}
