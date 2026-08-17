package br.com.bootcamp.xp_api.dto;

import java.util.List;
import java.util.UUID;

public record PreferenceDefineDTO(
        List<UUID> activityTypeIds
) {}
