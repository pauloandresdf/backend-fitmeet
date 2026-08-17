package br.com.bootcamp.xp_api.exception;

/**
 * E4 - Lançada quando o usuário não é encontrado no banco (HTTP 404 Not Found).
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
