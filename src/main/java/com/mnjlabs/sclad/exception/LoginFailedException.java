package com.mnjlabs.sclad.exception;

public class LoginFailedException extends LocalizedException {
    public LoginFailedException() {
        super("error.auth.badCredentials", "Wrong username or password");
    }
}
