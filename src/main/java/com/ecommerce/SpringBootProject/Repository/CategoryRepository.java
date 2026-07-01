package com.ecommerce.SpringBootProject.Repository;

import com.ecommerce.SpringBootProject.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository  extends JpaRepository<Category,Long> {
    Category findByCategoryName(String categoryName);
}
