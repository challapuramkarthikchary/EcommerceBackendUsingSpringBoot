package com.ecommerce.SpringBootProject.Repository;

import com.ecommerce.SpringBootProject.model.OrderItems;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItems,Long> {
}
