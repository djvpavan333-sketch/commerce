package com.project.commerce.service;

import com.project.commerce.exceptions.ResourceNotFoundException;
import com.project.commerce.model.Category;
import com.project.commerce.model.Product;
import com.project.commerce.payload.ProductDTO;
import com.project.commerce.repositories.CategoryRepository;
import com.project.commerce.repositories.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImplementation implements ProductService {

    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ModelMapper modelMapper;

    @Override
    public ProductDTO createProduct(Product product, Long categoryId) {
        Category category=categoryRepository.findById(categoryId).
                orElseThrow(()->new ResourceNotFoundException("Category","CategoryId",categoryId));
        product.setImage("default.png");
        double specialPrice= product.getPrice()-((product.getPrice()/100)*product.getDiscount());
        product.setSpecialPrice(specialPrice);
        product.setCategory(category);
        Product newProduct=productRepository.save(product);
        ProductDTO productDTO=modelMapper.map(newProduct, ProductDTO.class);
        return productDTO;
    }
}
