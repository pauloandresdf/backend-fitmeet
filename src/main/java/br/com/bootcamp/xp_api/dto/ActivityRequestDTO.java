package br.com.bootcamp.xp_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;
import java.util.UUID;

public record ActivityRequestDTO(
        @NotBlank(message = "O título não pode estar vazio.")
        String title,

        @NotBlank(message = "A descrição não pode estar vazia.")
        String description,

        @NotNull(message = "O tipo de atividade é obrigatório.")
        UUID activityTypeId,

        @NotNull(message = "A data agendada é obrigatória.")
        LocalDateTime scheduledDate,

        @NotNull(message = "A latitude é obrigatória.")
        Double latitude,

        @NotNull(message = "A longitude é obrigatória.")
        Double longitude,

        @NotNull(message = "Informe se a atividade é privada.")
        Boolean isPrivate,

        @Pattern(regexp = ".*\\.(png|jpg|jpeg)$", message = "A imagem deve ser um arquivo PNG ou JPG.")
        String image
) {}
