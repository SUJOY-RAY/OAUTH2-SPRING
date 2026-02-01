package com.rbcauth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rbcauth.model.Role;
import java.util.List;
import java.util.Optional;


public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}
