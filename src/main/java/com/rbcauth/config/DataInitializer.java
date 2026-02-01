package com.rbcauth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.rbcauth.model.Role;
import com.rbcauth.model.User;
import com.rbcauth.repository.RoleRepository;
import com.rbcauth.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    @Value("${app.default-admin-name}")
    private final String adminName;

    @Value("${app.default-admin-email}")
    private final String adminEmail;

    @Value("${app.default-admin-provider}")
    private final String adminProvider;

    @Value("${app.default-admin-provider-id}")
    private final String adminProviderId;

    @Override
    public void run(String... args) throws Exception {
        Role admin = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));
        Role user = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_USER")));

        if (userRepository.findByEmail(adminEmail).isEmpty()) {
            User u = new User();
            u.setEmail(adminEmail);
            u.setName(adminName);
            u.setProvider(adminEmail);
            u.setProviderId(adminProviderId);
            u.getRoles().add(admin);
            u.getRoles().add(user);
            userRepository.save(u);
        }
    }
}