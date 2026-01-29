package com.leenhouse.backend1.config;

import com.leenhouse.backend1.entity.User;
import com.leenhouse.backend1.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final AuthService authService;

    @Override
    public void run(String... args) {

        if (authService.findByEmail("admin@leenhouse.com").isEmpty()) {
            authService.createUser(
                    "admin@leenhouse.com",
                    "123456",
                    User.Role.ROLE_ADMIN);
        }

        if (authService.findByEmail("client@leenhouse.com").isEmpty()) {
            authService.createUser(
                    "client@leenhouse.com",
                    "123456",
                    User.Role.ROLE_CLIENT);
        }
    }
}
