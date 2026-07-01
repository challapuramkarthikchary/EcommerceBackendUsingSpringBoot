package com.ecommerce.SpringBootProject.service;

import com.ecommerce.SpringBootProject.Exceptions.ApiException;
import com.ecommerce.SpringBootProject.Exceptions.ResourceNotFoundException;
import com.ecommerce.SpringBootProject.Repository.CategoryRepository;
import com.ecommerce.SpringBootProject.model.Category;
import com.ecommerce.SpringBootProject.payload.CategoryDto;
import com.ecommerce.SpringBootProject.payload.CategoryResponse;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService{

//     private List<Category> categories = new ArrayList<>();
//     private Long nextId=1l;

     @Autowired
     private CategoryRepository categoryRepository;

     @Autowired
     private ModelMapper modelMapper;

    @Override
    public CategoryResponse getAllCategories(Integer pageNumber,Integer pageSize,String sortBy, String OrderBy) {
        Sort sortByAndOrder = OrderBy.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending() :Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Category> page = categoryRepository.findAll(pageable);
        List<Category>  category =page.getContent();
        if(category.isEmpty()){
            throw new ApiException("NO CATEGORY CREATED TILL NOW");
        }
        List<CategoryDto> categoryDtos = category.stream().map(c->modelMapper.map(c,CategoryDto.class)).toList();
        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setContent(categoryDtos);
        categoryResponse.setPageNumber(page.getNumber());
        categoryResponse.setPageSize(page.getSize());
        categoryResponse.setTotalElements(page.getTotalElements());
        categoryResponse.setTotalPages(page.getTotalPages());
        categoryResponse.setLastPage(page.isLast());
       return categoryResponse;
    }

    @Override
    public CategoryDto createCategory(CategoryDto categoryDto) {
//        category.setCategoryId(nextId++);
        categoryDto.setCategoryId(null);
        Category category = modelMapper.map(categoryDto,Category.class);
        Category categoryFromDb = categoryRepository.findByCategoryName(category.getCategoryName());
        if(categoryFromDb!=null){
            throw new ApiException("CATEGORY WITH THE "+category.getCategoryName()+" WAS ALREADY EXISTS !!!");
        }
        Category savedCategory = categoryRepository.save(category);
        CategoryDto savedCategoryDto = modelMapper.map(savedCategory,CategoryDto.class);
        return savedCategoryDto;
    }

    @Override
    public CategoryDto deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category","CategoryId",categoryId));
        categoryRepository.delete(category);
        return modelMapper.map(category,CategoryDto.class);
    }

    @Override
    public CategoryDto updateCategory(CategoryDto categoryDto, Long categoryId) {
            Category category = modelMapper.map(categoryDto,Category.class);
            Category updatingCategoryFromdb = categoryRepository.findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category","CategoryId",categoryId));
            updatingCategoryFromdb.setCategoryName(category.getCategoryName());

        category = categoryRepository.save(updatingCategoryFromdb);
        return    modelMapper.map(category,CategoryDto.class);

    }


}
