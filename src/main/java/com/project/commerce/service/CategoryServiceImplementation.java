package com.project.commerce.service;
import java.util.List;
import java.util.Optional;

import com.project.commerce.exceptions.APIException;
import com.project.commerce.exceptions.ResourceNotFoundException;
import com.project.commerce.payload.CategoryDTO;
import com.project.commerce.payload.CategoryResponse;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.project.commerce.model.Category;
import com.project.commerce.repositories.CategoryRepository;

@Service 
public class CategoryServiceImplementation implements CategoryService{

    @Autowired 
    private CategoryRepository categoryRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Override
    public CategoryResponse getAllCategories(Integer pageNumber,Integer pageSize,String sortBy,String sortOrder) {
        Sort sortByAndOrder=sortOrder.equalsIgnoreCase("asc")
                ?Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageDetails= PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Category> categoryPage=categoryRepository.findAll(pageDetails);
        List<Category> categories=categoryPage.getContent();
        if(categories.isEmpty())
            throw new APIException("There are no Categories in the database");
        List<CategoryDTO> categoryDTOS=categories.stream().map(
                category ->modelMapper.map(category, CategoryDTO.class)).toList();
        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setContent(categoryDTOS);
        categoryResponse.setPageNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalElements(categoryPage.getTotalElements());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        categoryResponse.setLastPage(categoryPage.isLast());
        return categoryResponse;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category category=modelMapper.map(categoryDTO,Category.class);
        Category saveCategory=categoryRepository.findByCategoryName(category.getCategoryName());
        if(saveCategory!=null)
            throw new APIException("Category with name "+saveCategory.getCategoryName()+" already exists !!!");
        categoryRepository.save(category);
        return modelMapper.map(category, CategoryDTO.class);
    }

    @Override
    public CategoryDTO deleteCategory(Long categoryId) {
        Optional<Category> optionalCategory=categoryRepository.findById(categoryId);
        
        categoryRepository.delete(optionalCategory.orElseThrow(
                ()->new ResourceNotFoundException("Customer","CustomerId",categoryId)));
        CategoryDTO deletedCategoryDTO=modelMapper.map(optionalCategory, CategoryDTO.class);
        return deletedCategoryDTO;
    }

    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryDTO,Long categoryId) {
        Category updatedcategory=categoryRepository.findById(categoryId).orElseThrow(
                ()-> new ResourceNotFoundException("Customer","CustomerId",categoryId));
        updatedcategory.setCategoryName(categoryDTO.getCategoryName());
        categoryRepository.save(updatedcategory);
        CategoryDTO updatedCategoryDTO=modelMapper.map(updatedcategory, CategoryDTO.class);
        return updatedCategoryDTO;
    }
    
}
