package com.ecommerce.SpringBootProject.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartDto {
    private Long cartid;
    private Double totalprice =0.0;
    private List<ProductDTO> products = new ArrayList<>();

}
