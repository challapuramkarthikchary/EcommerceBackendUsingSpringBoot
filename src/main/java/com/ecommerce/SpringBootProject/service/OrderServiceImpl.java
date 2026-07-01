package com.ecommerce.SpringBootProject.service;

import com.ecommerce.SpringBootProject.Exceptions.ApiException;
import com.ecommerce.SpringBootProject.Exceptions.ResourceNotFoundException;
import com.ecommerce.SpringBootProject.Repository.*;
import com.ecommerce.SpringBootProject.Repository.UserRepository.UserRepository;
import com.ecommerce.SpringBootProject.model.*;
import com.ecommerce.SpringBootProject.payload.OrderDto;
import com.ecommerce.SpringBootProject.payload.OrderItemDTO;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService{

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRespository orderRespository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CartService cartService;

    @Override
    @Transactional
    public OrderDto placeOrder(String emailId, Long addressId, String paymentMethod, String pgName, String pgPaymentId, String pgStatus, String pgResponseMessage) {
        //get the user cart
        Cart cart = cartRepository.findCartByEmail(emailId);
        if(cart==null){
            throw new ResourceNotFoundException("cart","emailId",emailId);
        }
        Address address = addressRepository.findById(addressId)
                .orElseThrow(()-> new ResourceNotFoundException("address","addressId",addressId));
        //create a new order with payment info
        Order order = new Order();
        order.setEmail(emailId);
        order.setOrderDate(LocalDate.now());
        order.setTotalAmount(cart.getTotalprice());
        order.setOrderStatus("order Accepted!!");
        order.setAddress(address);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(paymentMethod);     // <-- MOST IMPORTANT
        payment.setPgName(pgName);
        payment.setPgPaymentId(pgPaymentId);
        payment.setPgStatus(pgStatus);
        payment.setPgResponseMessage(pgResponseMessage);

        payment = paymentRepository.save(payment);

        order.setPayment(payment);
        Order savedOrder = orderRespository.save(order);

        //get the items from the cart into the order items
        List<CartItem> cartItems = cart.getCartItem();
        if(cartItems==null){
            throw new ApiException("cart is empty");
        }

        List<OrderItems> orderItems = new ArrayList<>();
        for(CartItem cartItem:cartItems){
            OrderItems orderItem = new OrderItems();
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setDiscount(cartItem.getDiscount());
            orderItem.setOrderedProductPrice(cartItem.getProductprice());
            orderItem.setOrder(savedOrder);
            orderItems.add(orderItem);
        }

        orderItems = orderItemRepository.saveAll(orderItems);

        //update product stock
        cart.getCartItem().forEach(item->{
            int quantity = item.getQuantity();
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity()-quantity);
            productRepository.save(product);

            //clear the cart
            cartService.deleteProductFromCart(cart.getCartId(),item.getProduct().getProductId());
        });

        //send back the order summary
        OrderDto orderDto = modelMapper.map(savedOrder,OrderDto.class);
        orderItems.forEach(item->{
            orderDto.getOrderItems().add(modelMapper.map(item, OrderItemDTO.class));
        });
        orderDto.setAddressId(addressId);
        return orderDto;
    }
}
