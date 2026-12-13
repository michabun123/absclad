package com.mnjlabs.sclad.controller;

import com.mnjlabs.sclad.dto.request.LoginRequest;
import com.mnjlabs.sclad.dto.response.UserResponse;
import com.mnjlabs.sclad.exception.LoginFailedException;
import com.mnjlabs.sclad.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authManager;
    private final SecurityContextRepository contextRepository;
    private final UserService users;

    public AuthController(AuthenticationManager authManager, SecurityContextRepository contextRepository,
                          UserService users) {
        this.authManager = authManager;
        this.contextRepository = contextRepository;
        this.users = users;
    }

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest req, HttpServletRequest request,
                              HttpServletResponse response) {
        Authentication auth;
        try {
            auth = authManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(req.username().strip(), req.password()));
        } catch (AuthenticationException e) {
            log.warn("Failed login for '{}' from {}", req.username(), request.getRemoteAddr());
            throw new LoginFailedException();
        }
        // new session id after sign-in (session fixation protection)
        if (request.getSession(false) != null) {
            request.changeSessionId();
        } else {
            request.getSession(true);
        }
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(auth);
        SecurityContextHolder.setContext(ctx);
        contextRepository.saveContext(ctx, request, response);
        log.info("User '{}' signed in", auth.getName());
        return users.get(auth.getName());
    }

    /** 200 with the user when signed in, 204 when not — lets the PWA decide between login screen and app. */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(users.get(auth.getName()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, Authentication auth) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        log.info("User '{}' signed out", auth == null ? "?" : auth.getName());
        return ResponseEntity.noContent().build();
    }
}
