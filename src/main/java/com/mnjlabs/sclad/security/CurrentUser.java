package com.mnjlabs.sclad.security;

import com.mnjlabs.sclad.domain.AppUser;
import com.mnjlabs.sclad.repository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** The signed-in user, for audit columns, logs and auto-filled names on the tally. */
@Component
public class CurrentUser {

    private final AppUserRepository users;

    public CurrentUser(AppUserRepository users) {
        this.users = users;
    }

    public String username() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null || !auth.isAuthenticated() ? "system" : auth.getName();
    }

    /** Full name as entered by the admin; falls back to the username. */
    public String fullName() {
        String username = username();
        return users.findByUsernameIgnoreCase(username).map(AppUser::getFullName).orElse(username);
    }
}
