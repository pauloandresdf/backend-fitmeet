package br.com.bootcamp.xp_api.exception;

/**
 * Lançada para erros de validação de negócio que devem retornar HTTP 400 Bad Request.
 * Exemplo: Validação E2 (formato de imagem inválido).
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
