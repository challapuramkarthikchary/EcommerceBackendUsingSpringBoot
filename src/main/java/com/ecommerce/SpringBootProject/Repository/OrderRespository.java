package com.ecommerce.SpringBootProject.Repository;

import com.ecommerce.SpringBootProject.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRespository extends JpaRepository<Order,Long> {
}
