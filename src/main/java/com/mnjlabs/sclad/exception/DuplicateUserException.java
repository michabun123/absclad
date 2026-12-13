package com.mnjlabs.sclad.exception;

public class DuplicateUserException extends LocalizedException {
    public DuplicateUserException(String username) {
        super("error.user.exists", "User " + username + " already exists", username);
    }
}
