package com.ecommerce.SpringBootProject.service;

import com.ecommerce.SpringBootProject.Exceptions.ApiException;
import com.ecommerce.SpringBootProject.Exceptions.ResourceNotFoundException;
import com.ecommerce.SpringBootProject.Repository.CartRepository;
import com.ecommerce.SpringBootProject.Repository.CategoryRepository;
import com.ecommerce.SpringBootProject.Repository.ProductRepository;
import com.ecommerce.SpringBootProject.model.Cart;
import com.ecommerce.SpringBootProject.model.Category;
import com.ecommerce.SpringBootProject.model.Product;
import com.ecommerce.SpringBootProject.payload.CartDto;
import com.ecommerce.SpringBootProject.payload.ProductDTO;
import com.ecommerce.SpringBootProject.payload.ProductResponse;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceIMPL implements ProductService {
    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private FileService fileService;

    @Value("${project.image}")
    private String path;

    @Override
    public ProductDTO addProduct(Long categoryId, ProductDTO productDTO) {

        productDTO.setProductId(null);
        Category category = categoryRepository.findById(categoryId).
                orElseThrow(()->new ResourceNotFoundException("category","categoryId",categoryId));

        List<Product> products = category.getProducts();
        for(int i=0;i<products.size();i++){
            if(products.get(i).getProductName().equals(productDTO.getProductName())){
                throw new ApiException("already Existed");
            }
        }

        Product product = modelMapper.map(productDTO,Product.class);
        product.setImage("default.png");
        product.setCategory(category);
        double specialPrice =  product.getPrice()-((product.getDiscount()*0.01)*product.getPrice());
        product.setSpecialPrice(specialPrice);
        Product savedProduct = productRepository.save(product);
        return modelMapper.map(savedProduct,ProductDTO.class);
    }

    @Override
    public ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String orderBy) {
        Sort sortByAndOrder = orderBy.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():
                Sort.by(sortBy).descending();

        Pageable pageDetails =  PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Product> pageProducts = productRepository.findAll(pageDetails);

        List<Product> products = pageProducts.getContent();
        if(products.isEmpty()){
            throw  new ApiException("NO PRODUCTS HAS BEEN ADDED !!!");
        }
        List<ProductDTO> productDTOS = products.stream().map(product -> modelMapper.map(product,ProductDTO.class)).toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);
        productResponse.setPageNumber(pageProducts.getNumber());
        productResponse.setPageSize(pageProducts.getSize());
        productResponse.setTotalElements(pageProducts.getTotalElements());
        productResponse.setTotalPages(pageProducts.getTotalPages());
        productResponse.setLastpage(pageProducts.isLast());
        return productResponse;

    }

    @Override
    public ProductResponse searchByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy, String orderBy) {


        Category category = categoryRepository.findById(categoryId).
                orElseThrow(()->new ResourceNotFoundException("category","categoryId",categoryId));

        Sort sortByAndOrder = orderBy.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():
                Sort.by(sortBy).descending();

        Pageable pageDetails =  PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Product> pageProducts = productRepository.findByCategoryOrderByPriceAsc(category,pageDetails);

        List<Product> products = pageProducts.getContent();
        if(products.isEmpty()){
            throw  new ApiException("CATEGORY NOT FOUND !!!");
        }
        List<ProductDTO> productDTOS = products.stream().map(product -> modelMapper.map(product,ProductDTO.class)).toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);
        productResponse.setPageNumber(pageProducts.getNumber());
        productResponse.setPageSize(pageProducts.getSize());
        productResponse.setTotalElements(pageProducts.getTotalElements());
        productResponse.setTotalPages(pageProducts.getTotalPages());
        productResponse.setLastpage(pageProducts.isLast());
        return productResponse;

    }

    @Override
    public ProductResponse searchProductByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String orderBy) {

        Sort sortByAndOrder = orderBy.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():
                Sort.by(sortBy).descending();

        Pageable pageDetails =  PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Product> pageProducts = productRepository.findByProductNameLikeIgnoreCase("%"+keyword+"%",pageDetails);

        List<Product> products = pageProducts.getContent();
        if(products.isEmpty()){
            throw  new ApiException("NO PRODUCT FOUND WITH KEYWORD !!!");
        }
        List<ProductDTO> productDTOS = products.stream().map(product -> modelMapper.map(product,ProductDTO.class)).toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);
        productResponse.setPageNumber(pageProducts.getNumber());
        productResponse.setPageSize(pageProducts.getSize());
        productResponse.setTotalElements(pageProducts.getTotalElements());
        productResponse.setTotalPages(pageProducts.getTotalPages());
        productResponse.setLastpage(pageProducts.isLast());

        return productResponse;
    }

    @Override
    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) {
        // get the existing product from db using the productid
        Product productFromDb = productRepository.findById(productId).orElseThrow(()-> new ResourceNotFoundException("product","productId",productId));

        Product product = modelMapper.map(productDTO,Product.class);
        //update the product info with the requestbody
        productFromDb.setProductName(product.getProductName());
        productFromDb.setDescription(product.getDescription());
        productFromDb.setQuantity(product.getQuantity());
        productFromDb.setDiscount(product.getDiscount());
        productFromDb.setPrice(product.getPrice());
        productFromDb.setSpecialPrice(product.getSpecialPrice());

        //save the product
        Product savedProduct = productRepository.save(productFromDb);

        //update the cart also
        List<Cart> carts = cartRepository.findCartsByProductId(productId);
        List<CartDto> cartDtos =carts.stream().map(cart->{
            CartDto cartDto = modelMapper.map(cart,CartDto.class);
            List<ProductDTO> products = cart.getCartItem().stream()
                    .map(p->modelMapper.map(p.getProduct(),ProductDTO.class)).collect(Collectors.toList());
            cartDto.setProducts(products);
            return cartDto;
        }).collect(Collectors.toList());

        cartDtos.forEach(cart->cartService.updateProductInCarts(cart.getCartid(),productId));


        return modelMapper.map(savedProduct,ProductDTO.class);
    }

    @Override
    public ProductDTO deleteProduct(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(()-> new ResourceNotFoundException("product","productId",productId));
        List<Cart> carts = cartRepository.findCartsByProductId(productId);
        carts.forEach(cart->cartService.deleteProductFromCart(cart.getCartId(),productId));

        productRepository.delete(product);
        return modelMapper.map(product,ProductDTO.class);
    }

    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {
        // get the product from the db
        Product productfromdb = productRepository.findById(productId).orElseThrow(()-> new ResourceNotFoundException("product","productId",productId));
        //upload the image to /image folder in server
        //get the filename of uploaded image
        String filename = fileService.uploadImage(path,image);
        //updating the new file name to the product
        productfromdb.setImage(filename);
//        save roduct
        Product updateProduct = productRepository.save(productfromdb);
        //return Dt0 after mapping product to DTO
        return modelMapper.map(updateProduct,ProductDTO.class);
    }




}
