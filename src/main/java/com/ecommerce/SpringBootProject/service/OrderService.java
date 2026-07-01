package com.ecommerce.SpringBootProject.service;

import com.ecommerce.SpringBootProject.payload.OrderDto;

public interface OrderService {
    OrderDto placeOrder(String emailId, Long addressId, String paymentMethod, String pgName, String pgPaymentId, String pgStatus, String pgResponseMessage);
}
