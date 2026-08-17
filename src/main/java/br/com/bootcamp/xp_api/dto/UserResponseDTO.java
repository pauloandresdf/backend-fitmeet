package br.com.bootcamp.xp_api.dto;

import java.util.List;
import java.util.UUID;

public record UserResponseDTO(
        UUID id,
        String name,
        String email,
        String cpf,
        String avatar,
        Integer xp,
        Integer level,
        List<AchievementDTO> achievements
) {}
