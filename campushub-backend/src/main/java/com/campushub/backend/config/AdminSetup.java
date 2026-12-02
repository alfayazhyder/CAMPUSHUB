package com.campushub.backend.config;

import com.campushub.backend.entity.User;
import com.campushub.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSetup implements CommandLineRunner {
    private final UserRepository users;
    private final String initialPassword;

    public AdminSetup(UserRepository users, @Value("${CAMPUSHUB_ADMIN_PASSWORD:}") String initialPassword) {
        this.users = users;
        this.initialPassword = initialPassword;
    }

    public void run(String... args) {
        if (users.count() == 0 && !initialPassword.isBlank()) {
            String hash = new BCryptPasswordEncoder().encode(initialPassword);
            users.save(new User("Administrator", "ADMIN", hash, "ADMIN", null, null));
        }
    }
}
