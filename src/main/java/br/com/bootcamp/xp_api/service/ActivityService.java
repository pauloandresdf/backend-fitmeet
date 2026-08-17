package br.com.bootcamp.xp_api.service;

import br.com.bootcamp.xp_api.dto.ActivityRequestDTO;
import br.com.bootcamp.xp_api.dto.ActivityResponseDTO;
import br.com.bootcamp.xp_api.entity.Activity;
import br.com.bootcamp.xp_api.entity.ActivityAddress;
import br.com.bootcamp.xp_api.entity.ActivityType;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.exception.BadRequestException;
import br.com.bootcamp.xp_api.exception.NotFoundException;
import br.com.bootcamp.xp_api.repository.ActivityAddressRepository;
import br.com.bootcamp.xp_api.repository.ActivityRepository;
import br.com.bootcamp.xp_api.repository.ActivityTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final ActivityAddressRepository addressRepository;
    private final ActivityTypeRepository typeRepository;
    private final GamificationService gamificationService;

    public List<ActivityResponseDTO> listActivities(User user, String title, UUID activityTypeId) {
        // Se não houver filtros, prioritiza interesses
        boolean prioritize = (title == null || title.isBlank()) && (activityTypeId == null);
        
        return activityRepository.listAvailableActivities(user, title, activityTypeId, prioritize).stream()
                .map(a -> mapToDTO(a, user))
                .collect(Collectors.toList());
    }

    public List<ActivityResponseDTO> listActivitiesByCreator(User creator) {
        return activityRepository.findByCreatorAndDeletedAtIsNull(creator).stream()
                .map(a -> mapToDTO(a, creator))
                .collect(Collectors.toList());
    }

    @Transactional
    public ActivityResponseDTO createActivity(User creator, ActivityRequestDTO request) {
        ActivityType type = typeRepository.findById(request.activityTypeId())
                .orElseThrow(() -> new NotFoundException("Tipo de atividade não encontrado."));

        Activity activity = Activity.builder()
                .title(request.title())
                .description(request.description())
                .image(request.image())
                .scheduledDate(request.scheduledDate())
                .isPrivate(request.isPrivate())
                .confirmationCode(generateConfirmationCode())
                .activityType(type)
                .creator(creator)
                .createdAt(LocalDateTime.now())
                .build();

        activity = activityRepository.save(activity);

        ActivityAddress address = ActivityAddress.builder()
                .latitude(request.latitude())
                .longitude(request.longitude())
                .activity(activity)
                .build();

        addressRepository.save(address);

        gamificationService.grantAchievement(creator, "Primeira Atividade Criada", "Criou sua primeira atividade no sistema");

        return mapToDTO(activity, creator);
    }

    @Transactional
    public void updateActivity(UUID id, User user, ActivityRequestDTO request) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Atividade não encontrada."));

        // E14: Apenas o criador pode editar
        checkOwnership(activity, user, "Apenas o criador da atividade pode editá-la.");

        ActivityType type = typeRepository.findById(request.activityTypeId())
                .orElseThrow(() -> new NotFoundException("Tipo de atividade não encontrado."));

        activity.setTitle(request.title());
        activity.setDescription(request.description());
        activity.setImage(request.image());
        activity.setScheduledDate(request.scheduledDate());
        activity.setIsPrivate(request.isPrivate());
        activity.setActivityType(type);

        activityRepository.save(activity);

        ActivityAddress address = addressRepository.findByActivity(activity)
                .orElse(ActivityAddress.builder().activity(activity).build());
        address.setLatitude(request.latitude());
        address.setLongitude(request.longitude());
        addressRepository.save(address);
    }

    @Transactional
    public void deleteActivity(UUID id, User user) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Atividade não encontrada."));

        // E15: Apenas o criador pode excluir
        checkOwnership(activity, user, "Apenas o criador da atividade pode exclui-la.");

        activity.setDeletedAt(LocalDateTime.now());
        activityRepository.save(activity);
    }

    @Transactional
    public void concludeActivity(UUID id, User user) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Atividade não encontrada."));

        // E17: Apenas o criador pode concluir
        checkOwnership(activity, user, "Apenas o criador da atividade pode concluí-la.");

        activity.setCompletedAt(LocalDateTime.now());
        activityRepository.save(activity);
    }

    private void checkOwnership(Activity activity, User user, String message) {
        if (!activity.getCreator().getId().equals(user.getId())) {
            throw new BadRequestException(message);
        }
    }

    private String generateConfirmationCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private ActivityResponseDTO mapToDTO(Activity a, User currentUser) {
        ActivityAddress addr = addressRepository.findByActivity(a).orElse(null);
        boolean isCreator = a.getCreator().getId().equals(currentUser.getId());

        return new ActivityResponseDTO(
                a.getId(),
                a.getTitle(),
                a.getDescription(),
                a.getImage(),
                a.getScheduledDate(),
                a.getIsPrivate(),
                isCreator ? a.getConfirmationCode() : null, // Segurança: apenas criador vê o código
                a.getActivityType().getId(),
                a.getActivityType().getName(),
                addr != null ? addr.getLatitude() : null,
                addr != null ? addr.getLongitude() : null,
                a.getCreator().getId(),
                a.getCreator().getName()
        );
    }
}
