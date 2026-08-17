package br.com.bootcamp.xp_api.service;

import br.com.bootcamp.xp_api.dto.PreferenceDefineDTO;
import br.com.bootcamp.xp_api.dto.PreferenceResponseDTO;
import br.com.bootcamp.xp_api.entity.ActivityType;
import br.com.bootcamp.xp_api.entity.Preference;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.exception.NotFoundException;
import br.com.bootcamp.xp_api.repository.ActivityTypeRepository;
import br.com.bootcamp.xp_api.repository.PreferenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PreferenceService {

    private final PreferenceRepository preferenceRepository;
    private final ActivityTypeRepository activityTypeRepository;

    public List<PreferenceResponseDTO> getUserPreferences(User user) {
        return preferenceRepository.findByUser(user).stream()
                .map(p -> new PreferenceResponseDTO(
                        p.getActivityType().getId(),
                        p.getActivityType().getName(),
                        p.getActivityType().getDescription(),
                        p.getActivityType().getImage()
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public void definePreferences(User user, PreferenceDefineDTO request) {
        // Limpa preferências antigas
        preferenceRepository.deleteByUser(user);

        if (request.activityTypeIds() != null) {
            List<Preference> newPreferences = request.activityTypeIds().stream()
                    .map(id -> {
                        ActivityType type = activityTypeRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Tipo de atividade não encontrado: " + id));
                        return Preference.builder()
                                .user(user)
                                .activityType(type)
                                .build();
                    })
                    .collect(Collectors.toList());

            preferenceRepository.saveAll(newPreferences);
        }
    }
}
