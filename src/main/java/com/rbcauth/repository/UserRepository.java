package com.rbcauth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rbcauth.model.User;
import java.util.Optional;


public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByProviderAndProviderId(String provider, String providerId);
}
