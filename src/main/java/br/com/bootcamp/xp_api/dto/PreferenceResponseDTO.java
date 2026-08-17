package br.com.bootcamp.xp_api.dto;

import java.util.UUID;

public record PreferenceResponseDTO(
        UUID id,
        String name,
        String description,
        String image
) {}
