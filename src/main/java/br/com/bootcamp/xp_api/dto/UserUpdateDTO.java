package br.com.bootcamp.xp_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserUpdateDTO(
        @NotBlank(message = "O nome não pode estar vazio.")
        String name,

        @NotBlank(message = "O e-mail não pode estar vazio.")
        @Email(message = "E-mail inválido.")
        String email,

        @NotBlank(message = "A senha não pode estar vazia.")
        String password
) {}
