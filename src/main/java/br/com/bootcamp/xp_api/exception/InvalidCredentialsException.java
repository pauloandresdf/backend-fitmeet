package br.com.bootcamp.xp_api.exception;

/**
 * E5 - Lançada quando a senha fornecida não corresponde à cadastrada (HTTP 401 Unauthorized).
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
