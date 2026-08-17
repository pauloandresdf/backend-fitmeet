package br.com.bootcamp.xp_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequestDTO(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 11, max = 11) String cpf,
        @NotBlank @Size(min = 8) String password
) {}
