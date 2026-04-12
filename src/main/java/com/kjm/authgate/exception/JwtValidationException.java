package com.kjm.authgate.exception;

import org.springframework.security.core.AuthenticationException;

public class JwtValidationException extends AuthenticationException {
    public JwtValidationException(String message) { super(message); }
    public JwtValidationException(String message, Throwable cause) { super(message, cause); }
}