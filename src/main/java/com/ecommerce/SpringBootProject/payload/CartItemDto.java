package com.ecommerce.SpringBootProject.payload;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDto {
    private Long cartItemId;
    private CartDto cartDto;
    private ProductDTO productDTO;
    private Integer quantity;
    private Double discount;
    private Double productPrice;


}
