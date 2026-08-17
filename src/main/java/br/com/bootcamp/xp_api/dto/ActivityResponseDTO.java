package br.com.bootcamp.xp_api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ActivityResponseDTO(
        UUID id,
        String title,
        String description,
        String image,
        LocalDateTime scheduledDate,
        Boolean isPrivate,
        String confirmationCode, // Null if not creator
        UUID activityTypeId,
        String activityTypeName,
        Double latitude,
        Double longitude,
        UUID creatorId,
        String creatorName
) {}
