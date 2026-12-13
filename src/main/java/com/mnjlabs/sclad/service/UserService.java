package com.mnjlabs.sclad.service;

import com.mnjlabs.sclad.domain.AppUser;
import com.mnjlabs.sclad.domain.Role;
import com.mnjlabs.sclad.dto.request.UserCreateRequest;
import com.mnjlabs.sclad.dto.request.UserUpdateRequest;
import com.mnjlabs.sclad.dto.response.UserResponse;
import com.mnjlabs.sclad.exception.BusinessValidationException;
import com.mnjlabs.sclad.exception.DuplicateUserException;
import com.mnjlabs.sclad.exception.LocalizedException;
import com.mnjlabs.sclad.repository.AppUserRepository;
import com.mnjlabs.sclad.security.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final CurrentUser currentUser;

    public UserService(AppUserRepository users, PasswordEncoder encoder, CurrentUser currentUser) {
        this.users = users;
        this.encoder = encoder;
        this.currentUser = currentUser;
    }

    public List<UserResponse> list() {
        return users.findAllByOrderByUsernameAsc().stream().map(UserResponse::of).toList();
    }

    public UserResponse get(String username) {
        return users.findByUsernameIgnoreCase(username).map(UserResponse::of)
                .orElseThrow(() -> new UserNotFoundException(username));
    }

    @Transactional
    public UserResponse create(UserCreateRequest req) {
        String username = req.username().toLowerCase(Locale.ROOT);
        if (users.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateUserException(username);
        }
        AppUser u = new AppUser();
        u.setUsername(username);
        u.setFullName(req.fullName().strip());
        u.setRole(req.role());
        u.setPasswordHash(encoder.encode(req.password()));
        AppUser saved = users.save(u);
        log.info("User '{}' ({}) created by {}", saved.getUsername(), saved.getRole(), currentUser.username());
        return UserResponse.of(saved);
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest req) {
        AppUser u = users.findById(id).orElseThrow(() -> new UserNotFoundException(String.valueOf(id)));
        boolean self = u.getUsername().equalsIgnoreCase(currentUser.username());
        if (self && (!req.enabled() || req.role() != Role.ADMIN)) {
            // an admin must not lock themselves out
            throw new BusinessValidationException("error.user.selfLockout", "You cannot disable or demote yourself");
        }
        u.setFullName(req.fullName().strip());
        u.setRole(req.role());
        u.setEnabled(req.enabled());
        if (req.password() != null && !req.password().isBlank()) {
            u.setPasswordHash(encoder.encode(req.password()));
        }
        log.info("User '{}' updated by {} (role={}, enabled={}, passwordChanged={})", u.getUsername(),
                currentUser.username(), u.getRole(), u.isEnabled(), req.password() != null && !req.password().isBlank());
        return UserResponse.of(u);
    }

    public static class UserNotFoundException extends LocalizedException {
        public UserNotFoundException(String who) {
            super("error.user.notFound", "User " + who + " not found", who);
        }
    }
}
