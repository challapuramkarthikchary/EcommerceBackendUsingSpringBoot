package com.ecommerce.SpringBootProject.controller;


import com.ecommerce.SpringBootProject.Repository.CartRepository;
import com.ecommerce.SpringBootProject.model.Cart;
import com.ecommerce.SpringBootProject.payload.CartDto;
import com.ecommerce.SpringBootProject.service.CartService;
import com.ecommerce.SpringBootProject.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CartController {
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private AuthUtil authUtil;
    @Autowired
    private CartService cartService;

    @PostMapping("/carts/products/{productId}/quantity/{quantity}")
    public ResponseEntity<CartDto> addproductToCart(@PathVariable  Long productId, @PathVariable Integer quantity){
        CartDto cartDto = cartService.addProductToCart(productId,quantity);
        return new ResponseEntity<CartDto>(cartDto, HttpStatus.CREATED);
    }

    @GetMapping("/carts")
    public ResponseEntity<List<CartDto>> getCarts(){
        List<CartDto> cartDtos = cartService.getAllCarts();
        return new ResponseEntity<>(cartDtos,HttpStatus.FOUND);
    }

    @GetMapping("/carts/users/cart")
    public ResponseEntity<CartDto> getCartById(){
        String emailid = authUtil.loggedInEmail();
        Cart cart = cartRepository.findCartByEmail(emailid);
        Long cartId = cart.getCartId();
        CartDto cartDto = cartService.getCart(emailid,cartId);
        return new ResponseEntity<>(cartDto,HttpStatus.OK);
    }

    @PutMapping("/cart/products/{productId}/quantity/{operation}")
    public ResponseEntity<CartDto> updateCartProduct(@PathVariable Long productId,String operation){
        CartDto cartDto = cartService
                .updateProductQuantityInCart(productId,operation
                        .equalsIgnoreCase("delete")?-1:1);
        return new ResponseEntity<>(cartDto,HttpStatus.OK);
    }

    @DeleteMapping("/carts/{cartId}/product/{productId}")
    public ResponseEntity<String> deleteProductFromCart(
            @PathVariable Long cartId,
            @PathVariable Long productId
    ){
        String status = cartService.deleteProductFromCart(cartId,productId);
        return new ResponseEntity<>(status,HttpStatus.OK);
    }
}
