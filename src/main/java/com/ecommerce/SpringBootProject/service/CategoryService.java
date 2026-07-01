package com.ecommerce.SpringBootProject.service;

import com.ecommerce.SpringBootProject.payload.CategoryDto;
import com.ecommerce.SpringBootProject.payload.CategoryResponse;

public interface CategoryService {
    CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String OrderBy);

    CategoryDto createCategory(CategoryDto categoryDto);

    CategoryDto deleteCategory(Long categoryId);

    CategoryDto updateCategory(CategoryDto categoryDto, Long categoryId);

}
