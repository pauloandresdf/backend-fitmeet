package br.com.bootcamp.xp_api.exception;

/**
 * E3 - Lançada quando CPF ou e-mail já pertence a outro usuário (HTTP 409 Conflict).
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
