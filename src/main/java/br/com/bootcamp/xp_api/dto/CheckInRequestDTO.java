package br.com.bootcamp.xp_api.dto;

import jakarta.validation.constraints.NotBlank;

public record CheckInRequestDTO(
        @NotBlank(message = "O código de confirmação é obrigatório.")
        String confirmationCode
) {}
