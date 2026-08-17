package br.com.bootcamp.xp_api.service;

import br.com.bootcamp.xp_api.entity.Activity;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.exception.BadRequestException;
import br.com.bootcamp.xp_api.repository.ActivityAddressRepository;
import br.com.bootcamp.xp_api.repository.ActivityRepository;
import br.com.bootcamp.xp_api.repository.ActivityTypeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivityServiceTest {

    @Mock
    private ActivityRepository activityRepository;
    @Mock
    private ActivityAddressRepository addressRepository;
    @Mock
    private ActivityTypeRepository typeRepository;
    @Mock
    private GamificationService gamificationService;

    @InjectMocks
    private ActivityService activityService;

    @Test
    @DisplayName("E14/E15/E17: Deve lançar BadRequestException se usuário não for o criador")
    void checkOwnership_ShouldThrowBadRequest_WhenNotCreator() {
        User creator = User.builder().id(UUID.randomUUID()).build();
        User notCreator = User.builder().id(UUID.randomUUID()).build();
        Activity activity = Activity.builder().creator(creator).build();

        when(activityRepository.findById(any())).thenReturn(Optional.of(activity));

        assertThrows(BadRequestException.class, () -> activityService.deleteActivity(UUID.randomUUID(), notCreator));
    }
    @Test
    @DisplayName("Deve chamar o repositório com filtro de tipo")
    void listActivities_ShouldCallRepositoryWithTypeFilter() {
        User user = User.builder().id(UUID.randomUUID()).build();
        UUID typeId = UUID.randomUUID();

        activityService.listActivities(user, "Title", typeId);

        verify(activityRepository).listAvailableActivities(eq(user), eq("Title"), eq(typeId), anyBoolean());
    }
}
