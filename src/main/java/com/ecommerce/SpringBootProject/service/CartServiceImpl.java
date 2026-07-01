package com.ecommerce.SpringBootProject.service;

import ch.qos.logback.core.model.Model;
import com.ecommerce.SpringBootProject.Exceptions.ApiException;
import com.ecommerce.SpringBootProject.Exceptions.ResourceNotFoundException;
import com.ecommerce.SpringBootProject.Repository.CartItemRepository;
import com.ecommerce.SpringBootProject.Repository.CartRepository;
import com.ecommerce.SpringBootProject.Repository.ProductRepository;
import com.ecommerce.SpringBootProject.model.Cart;
import com.ecommerce.SpringBootProject.model.CartItem;
import com.ecommerce.SpringBootProject.model.Product;
import com.ecommerce.SpringBootProject.payload.CartDto;
import com.ecommerce.SpringBootProject.payload.ProductDTO;
import com.ecommerce.SpringBootProject.util.AuthUtil;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class CartServiceImpl  implements  CartService{

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private AuthUtil authutil;
    @Override
    public CartDto addProductToCart(Long productId, Integer quantity) {
        //find the exiting car ot create one
       Cart cart = createCart();
        //retrieve the product details
       Product product = productRepository.findById(productId).orElseThrow(()-> new ResourceNotFoundException("product","productId",productId));
        //perform validations
        CartItem cartItem =  cartItemRepository.findCartItemByProductIdAndCartId(cart.getCartId(),productId);
        if(cartItem!=null){
            throw new ApiException("product"+product.getProductName()+"was already exist");
        }
        if(product.getQuantity()==0){
            throw  new ApiException(product.getProductName()+"is not available");
        }

        if(product.getQuantity()<=quantity){
            throw  new ApiException("please make an order of the "+product.getProductName()+" less than or equal to the quantity"+product.getQuantity()+".");
        }
        //create cart item
        CartItem newcartitem = new CartItem();
        newcartitem.setCart(cart);
        newcartitem.setQuantity(quantity);
        newcartitem.setDiscount(product.getDiscount());
        newcartitem.setProductprice(product.getSpecialPrice());
        newcartitem.setProduct(product);


        //save cart item
        cartItemRepository.save(newcartitem);
        product.setQuantity(product.getQuantity());

        cart.setTotalprice(cart.getTotalprice()+(product.getSpecialPrice()*quantity));
        cartRepository.save(cart);
//        return update cart
        CartDto cartDto =modelMapper.map(cart,CartDto.class);

        List<CartItem> cartItems = cart.getCartItem();
        Stream<ProductDTO> productDtoStream = cartItems.stream().map(item->{
            ProductDTO map = modelMapper.map(item.getProduct(),ProductDTO.class);
            map.setQuantity(item.getQuantity());
            return map;
        });

        cartDto.setProducts(productDtoStream.toList());
        return cartDto;

    }

    @Override
    public List<CartDto> getAllCarts() {
         List<Cart> carts = cartRepository.findAll();
         if(carts.size()==0){
             throw new ApiException("NO CART EXISTS");
         }

         List<CartDto> cartDtos = carts.stream().map(cart -> {
             CartDto cartDto = modelMapper.map(cart,CartDto.class);

             List<ProductDTO> products = cart.getCartItem().stream().map(cartItem -> {
                 ProductDTO productDTO = modelMapper.map(cartItem.getProduct(),ProductDTO.class);
                 productDTO.setQuantity(cartItem.getQuantity());
                 return productDTO;
             }).collect(Collectors.toList());

             cartDto.setProducts(products);
             return cartDto;
         }).collect(Collectors.toList());
         return cartDtos;
    }

    @Override
    public CartDto getCart(String emailid, Long cartId) {
       Cart cart = cartRepository.findCartByEmailAndCartId(emailid,cartId);
       if(cart==null){
           throw new ResourceNotFoundException("cart","cartId",cartId);
       }
       CartDto cartDto = modelMapper.map(cart,CartDto.class);
       cart.getCartItem().forEach(c->c.getProduct().setQuantity(c.getQuantity()));
        List<ProductDTO> products = cart.getCartItem().stream()
                .map(p->modelMapper.map(p.getProduct(),ProductDTO.class)).collect(Collectors.toList());
        cartDto.setProducts(products);
       return cartDto;
    }

    @Override
    @Transactional
    public CartDto updateProductQuantityInCart(Long productId, Integer quantity) {
        String emailId = authutil.loggedInEmail();
        Cart usercart = cartRepository.findCartByEmail(emailId);
        Long cartId = usercart.getCartId();

        Cart cart = cartRepository
                .findById(cartId).orElseThrow(
                        ()-> new ResourceNotFoundException("cart","cartId",cartId));
        Product product = productRepository.findById(productId).orElseThrow(()-> new ResourceNotFoundException("product","productId",productId));
        if(product.getQuantity()==0){
            throw  new ApiException(product.getProductName()+"is not available");
        }

        if(product.getQuantity()<=quantity){
            throw  new ApiException("please make an order of the "+product.getProductName()+" less than or equal to the quantity"+product.getQuantity()+".");
        }

        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cartId,productId);
        if(cartItem==null){
            throw new ApiException("Product"+product.getProductName()+ " not available");
        }

        int newQuantity = cartItem.getQuantity()+quantity;

        if(newQuantity<0){
            throw new ApiException("the resulting Quantity cannot be negative");
        }

        if(newQuantity ==0){
            deleteProductFromCart(cartId,productId);
        }else{
            cartItem.setProductprice(product.getSpecialPrice());
            cartItem.setQuantity(cartItem.getQuantity()+quantity);
            cartItem.setDiscount(product.getDiscount());
            cart.setTotalprice(cart.getTotalprice()+(cartItem.getProductprice()*quantity));
            cartRepository.save(cart);
        }


        CartItem updateItem = cartItemRepository.save(cartItem);

        if(updateItem.getQuantity()==0){
            cartItemRepository.deleteById(updateItem.getCartItemId());
        }

        CartDto cartDto = modelMapper.map(cart,CartDto.class);
        List<CartItem> cartItems = cart.getCartItem();

        Stream<ProductDTO> productStream = cartItems.stream().map(item->{
            ProductDTO prd = modelMapper.map(item.getProduct(),ProductDTO.class);
            prd.setQuantity(item.getQuantity());
            return prd;
        });

        cartDto.setProducts(productStream.toList());
        return cartDto;
    }

    @Override
    public String deleteProductFromCart(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(()-> new ResourceNotFoundException("cart","cartId",cartId));
        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cartId,productId);

        if(cartItem == null){
            throw new ResourceNotFoundException("product","productId",productId);
        }
        cart.setTotalprice(cart.getTotalprice()-(cartItem.getProductprice()*cartItem.getQuantity()));
        cartItemRepository.deleteCartItemByProductAndCartId(cartId,productId);
        return "product"+cartItem.getProduct().getProductName()+" removed";

    }

    @Override
    public void updateProductInCarts(Long cartId, Long productId) {
        Cart cart = cartRepository
                .findById(cartId).orElseThrow(
                        ()-> new ResourceNotFoundException("cart","cartId",cartId));
        Product product = productRepository.findById(productId).orElseThrow(()-> new ResourceNotFoundException("product","productId",productId));
        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cartId,productId);

        if(cartItem==null){
            throw new ApiException("product "+product.getProductName()+" is not available in the cart");
        }

        double cartPrice = cart.getTotalprice()
                -(cartItem.getProductprice()*cartItem.getQuantity());
        cartItem.setProductprice((product.getSpecialPrice()));
        cart.setTotalprice(cartPrice
                +(cartItem.getProductprice()*cartItem.getQuantity()));

        cartItem = cartItemRepository.save(cartItem);


    }


    private Cart createCart(){
        Cart usercart = cartRepository.findCartByEmail(authutil.loggedInEmail());
        if(usercart!=null){
            return usercart;
        }
        Cart cart = new Cart();
        cart.setTotalprice(0.00);
        cart.setUser(authutil.loggedInUser());
        return cartRepository.save(cart);
    }
}
