package com.ecommerce.SpringBootProject.service;

import com.ecommerce.SpringBootProject.payload.ProductDTO;
import com.ecommerce.SpringBootProject.payload.ProductResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProductService{


    ProductDTO addProduct(Long categoryId, ProductDTO product);



    ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String orderBy);

    ProductResponse searchByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy, String orderBy);

    ProductResponse searchProductByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String orderBy);

    ProductDTO updateProduct(Long productId, ProductDTO product);


    ProductDTO deleteProduct(Long productId);

    ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException;
}
