package com.ecommerce.SpringBootProject.controller;

import com.ecommerce.SpringBootProject.Config.AppConstants;
import com.ecommerce.SpringBootProject.payload.CategoryDto;
import com.ecommerce.SpringBootProject.payload.CategoryResponse;
import com.ecommerce.SpringBootProject.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class CategoryController {
    @Autowired
    private CategoryService categoryService;


    @GetMapping("/api/public/categories")
    public ResponseEntity<CategoryResponse> getAllCategories(
            @RequestParam(name ="pageNumber" , defaultValue = AppConstants.PAGE_NUMBER, required = false)Integer pageNumber ,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false)Integer pageSize,
            @RequestParam(name="sortBy", defaultValue = AppConstants.SORT_BY_CATEGORY,required = false)String sortBy,
            @RequestParam(name = "OrderBy", defaultValue = AppConstants.SORT_DIR, required = false)String OrderBy
    ){
        CategoryResponse categoryResponse = categoryService.getAllCategories(pageNumber,pageSize,sortBy,OrderBy);
       return new ResponseEntity<>(categoryResponse,HttpStatus.OK);
    }

    @PostMapping("/api/public/categories")
    public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CategoryDto categoryDto){
        CategoryDto savedCategory = categoryService.createCategory(categoryDto);
        return new ResponseEntity<>(savedCategory,HttpStatus.CREATED);
    }

    @DeleteMapping("/api/admin/categories/{categoryId}")
    public ResponseEntity<CategoryDto> deleteCategory( @PathVariable Long categoryId){
            CategoryDto deletedcategory = categoryService.deleteCategory(categoryId);
            return new ResponseEntity<>(deletedcategory,HttpStatus.OK);
    }


    @PutMapping("/api/admin/categories/{categoryId}")
    public ResponseEntity<CategoryDto> updateCategory( @Valid @RequestBody CategoryDto categoryDto,@PathVariable Long categoryId){

        CategoryDto savedCategoryDTO = categoryService.updateCategory(categoryDto,categoryId);
            return new ResponseEntity<>(savedCategoryDTO,HttpStatus.OK);

    }

}
