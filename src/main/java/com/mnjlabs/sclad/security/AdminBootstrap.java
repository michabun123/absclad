package com.mnjlabs.sclad.security;

import com.mnjlabs.sclad.domain.AppUser;
import com.mnjlabs.sclad.domain.Role;
import com.mnjlabs.sclad.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates the first ADMIN from {@code ADMIN_USERNAME} / {@code ADMIN_PASSWORD} when the user table is empty.
 * Does nothing once any user exists, so the password can be changed in the app afterwards.
 */
@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    public AdminBootstrap(AppUserRepository users, PasswordEncoder encoder,
                          @Value("${sclad.admin.username:admin}") String username,
                          @Value("${sclad.admin.password:}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        if (password == null || password.length() < 8) {
            log.warn("No users exist and ADMIN_PASSWORD is not set (min 8 chars) - nobody can sign in yet");
            return;
        }
        AppUser admin = new AppUser();
        admin.setUsername(username.toLowerCase());
        admin.setFullName("Administrator");
        admin.setRole(Role.ADMIN);
        admin.setPasswordHash(encoder.encode(password));
        users.save(admin);
        log.info("Created initial admin user '{}'", admin.getUsername());
    }
}
