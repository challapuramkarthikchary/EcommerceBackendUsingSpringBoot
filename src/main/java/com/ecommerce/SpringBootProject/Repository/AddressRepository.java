package com.ecommerce.SpringBootProject.Repository;

import com.ecommerce.SpringBootProject.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AddressRepository extends JpaRepository<Address,Long> {
}
