package com.megasupply.pos_backend.security;

import com.megasupply.pos_backend.entity.User;
import com.megasupply.pos_backend.entity.enums.Role;
import com.megasupply.pos_backend.repo.UserRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the FIRST administrator on a brand-new installation.
 *
 * Registering users needs an administrator, so on an empty database nobody could ever log in.
 * When there are no users at all and BOOTSTRAP_ADMIN_USERNAME / BOOTSTRAP_ADMIN_PASSWORD are set
 * (in the .env file), this creates that one administrator. It does NOTHING once any user exists,
 * so leaving the variables in place later cannot create or reset an account.
 */
@Component
@Slf4j
public class AdminBootstrap implements ApplicationRunner {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public AdminBootstrap(UserRepo userRepo,
                          PasswordEncoder passwordEncoder,
                          @Value("${app.bootstrap.admin-username:}") String username,
                          @Value("${app.bootstrap.admin-password:}") String password) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepo.count() > 0) {
            return; // users already exist: never create or change an account
        }

        if (username == null || username.isBlank() || password == null || password.length() < 8) {
            log.warn("There are no users yet, so nobody can log in. Set BOOTSTRAP_ADMIN_USERNAME and "
                    + "BOOTSTRAP_ADMIN_PASSWORD (at least 8 characters) in the .env file and restart.");
            return;
        }

        User admin = new User();
        admin.setUsername(username.trim());
        admin.setFullName("Administrator");
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        userRepo.save(admin);

        log.warn("The first administrator '{}' was created. Log in, change the password, and REMOVE "
                + "BOOTSTRAP_ADMIN_PASSWORD from the .env file.", admin.getUsername());
    }
}
