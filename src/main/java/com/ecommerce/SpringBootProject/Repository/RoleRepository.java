package com.ecommerce.SpringBootProject.Repository;

import com.ecommerce.SpringBootProject.model.AppRole;
import com.ecommerce.SpringBootProject.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role,Long> {
   Optional<Role> findByRoleName(AppRole appRole);
}
