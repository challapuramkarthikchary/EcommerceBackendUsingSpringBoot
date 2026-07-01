package com.ecommerce.SpringBootProject.controller;


import com.ecommerce.SpringBootProject.Config.AppConstants;
import com.ecommerce.SpringBootProject.payload.ProductDTO;
import com.ecommerce.SpringBootProject.payload.ProductResponse;
import com.ecommerce.SpringBootProject.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping("/admin/categories/{categoryId}/product")
    public ResponseEntity<ProductDTO> addProduct( @Valid @RequestBody ProductDTO productDTO,
                                                @PathVariable Long categoryId ){
        ProductDTO savedProductDto = productService.addProduct(categoryId,productDTO);
        return new ResponseEntity<>(savedProductDto, HttpStatus.CREATED);
    }

    @GetMapping("/public/products")
    public ResponseEntity<ProductResponse> getAllProducts(
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE , required = false) Integer pageSize,
            @RequestParam(name = "sortBy" , defaultValue = AppConstants.SORT_PRODUCT_BY, required = false) String sortBy,
            @RequestParam(name = "orderBy", defaultValue = AppConstants.SORT_DIR , required = false) String orderBy
            ){
        ProductResponse productResponse = productService.getAllProducts(pageNumber,pageSize,sortBy,orderBy);
        return new ResponseEntity<>(productResponse,HttpStatus.OK);
    }

    @GetMapping("/public/categories/{categoryId}/products")
    public ResponseEntity<ProductResponse> getProductsByCategory(@PathVariable Long categoryId,
                                                                 @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
                                                                 @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE , required = false) Integer pageSize,
                                                                 @RequestParam(name = "sortBy" , defaultValue = AppConstants.SORT_PRODUCT_BY, required = false) String sortBy,
                                                                 @RequestParam(name = "orderBy", defaultValue = AppConstants.SORT_DIR , required = false) String orderBy){
        ProductResponse productResponse = productService.searchByCategory(categoryId,pageNumber,pageSize,sortBy,orderBy);
        return new ResponseEntity<>(productResponse,HttpStatus.OK);
    }


    @GetMapping("/public/products/keyword/{keyword}")
    public ResponseEntity<ProductResponse> getProductsByKeyword(@PathVariable String keyword,
                                                                 @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
                                                                @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE , required = false) Integer pageSize,
                                                                @RequestParam(name = "sortBy" , defaultValue = AppConstants.SORT_PRODUCT_BY, required = false) String sortBy,
                                                                @RequestParam(name = "orderBy", defaultValue = AppConstants.SORT_DIR , required = false) String orderBy
    ){
        ProductResponse productResponse = productService.searchProductByKeyword(keyword,pageNumber,pageSize,sortBy,orderBy);
        return new ResponseEntity<>(productResponse,HttpStatus.FOUND);
    }

    @PutMapping("/admin/products/{productId}")
    public ResponseEntity<ProductDTO> updateProduct(@Valid @RequestBody ProductDTO productDTO, @PathVariable Long productId){
        ProductDTO updatedProductDto = productService.updateProduct(productId,productDTO);
        return new ResponseEntity<>(updatedProductDto,HttpStatus.OK);

    }

    @DeleteMapping("/admin/products/{productId}")
   public ResponseEntity<ProductDTO> deleteProduct(@PathVariable Long productId){
        ProductDTO deletedProduct  = productService.deleteProduct(productId);
        return new ResponseEntity<>(deletedProduct,HttpStatus.OK);
   }

   @PutMapping("/products/{productId}/image")
   public ResponseEntity<ProductDTO> updateProductImage(@PathVariable Long productId,
                                                        @RequestParam("image")MultipartFile image) throws IOException {
       ProductDTO updateProduct = productService.updateProductImage(productId,image);
       return new ResponseEntity<>(updateProduct,HttpStatus.OK);
   }



}
