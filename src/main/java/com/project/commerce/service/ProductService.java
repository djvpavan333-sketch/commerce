package com.project.commerce.service;

import com.project.commerce.model.Product;
import com.project.commerce.payload.ProductDTO;

public interface ProductService {
    ProductDTO createProduct(Product product, Long categoryId);
}
