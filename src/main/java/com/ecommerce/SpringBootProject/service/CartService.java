package com.ecommerce.SpringBootProject.service;

import com.ecommerce.SpringBootProject.payload.CartDto;
import org.springframework.stereotype.Service;

import java.util.List;

public interface CartService {
        CartDto addProductToCart(Long productId, Integer quantity);

    List<CartDto> getAllCarts();

    CartDto getCart(String emailid, Long cartId);

    CartDto updateProductQuantityInCart(Long productId, Integer quantity);

    String deleteProductFromCart(Long cartId, Long productId);

    void updateProductInCarts(Long cartId, Long productId);
}
