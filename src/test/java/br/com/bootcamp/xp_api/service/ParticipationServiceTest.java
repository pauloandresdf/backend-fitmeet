package br.com.bootcamp.xp_api.service;

import br.com.bootcamp.xp_api.dto.CheckInRequestDTO;
import br.com.bootcamp.xp_api.entity.Activity;
import br.com.bootcamp.xp_api.entity.ActivityParticipant;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.exception.BadRequestException;
import br.com.bootcamp.xp_api.exception.ConflictException;
import br.com.bootcamp.xp_api.repository.ActivityParticipantRepository;
import br.com.bootcamp.xp_api.repository.ActivityRepository;
import br.com.bootcamp.xp_api.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParticipationServiceTest {

    @Mock
    private ActivityRepository activityRepository;
    @Mock
    private ActivityParticipantRepository participantRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private GamificationService gamificationService;

    @InjectMocks
    private ParticipationService participationService;

    @Test
    @DisplayName("E7: Deve lançar ConflictException se usuário já estiver inscrito")
    void subscribe_ShouldThrowConflict_WhenAlreadySubscribed() {
        User user = User.builder().id(UUID.randomUUID()).build();
        Activity activity = Activity.builder().id(UUID.randomUUID()).creator(User.builder().id(UUID.randomUUID()).build()).build();

        when(activityRepository.findById(any())).thenReturn(Optional.of(activity));
        when(participantRepository.existsByActivityAndUser(activity, user)).thenReturn(true);

        assertThrows(ConflictException.class, () -> participationService.subscribe(activity.getId(), user));
    }

    @Test
    @DisplayName("E8: Deve lançar BadRequestException se o criador tentar se inscrever")
    void subscribe_ShouldThrowBadRequest_WhenCreatorSubscribes() {
        User creator = User.builder().id(UUID.randomUUID()).build();
        Activity activity = Activity.builder().id(UUID.randomUUID()).creator(creator).build();

        when(activityRepository.findById(any())).thenReturn(Optional.of(activity));

        assertThrows(BadRequestException.class, () -> participationService.subscribe(activity.getId(), creator));
    }

    @Test
    @DisplayName("E10: Deve lançar BadRequestException se o código de confirmação estiver errado")
    void checkIn_ShouldThrowBadRequest_WhenCodeIsWrong() {
        User user = User.builder().id(UUID.randomUUID()).build();
        Activity activity = Activity.builder().id(UUID.randomUUID()).confirmationCode("CORRECT").build();
        CheckInRequestDTO request = new CheckInRequestDTO("WRONG");

        when(activityRepository.findById(any())).thenReturn(Optional.of(activity));

        assertThrows(BadRequestException.class, () -> participationService.checkIn(activity.getId(), user, request));
    }

    @Test
    @DisplayName("E11: Deve lançar ConflictException se check-in já foi realizado")
    void checkIn_ShouldThrowConflict_WhenAlreadyConfirmed() {
        User user = User.builder().id(UUID.randomUUID()).build();
        Activity activity = Activity.builder().id(UUID.randomUUID()).confirmationCode("CODE").build();
        ActivityParticipant participant = ActivityParticipant.builder().user(user).activity(activity).approved(true).confirmedAt(LocalDateTime.now()).build();
        CheckInRequestDTO request = new CheckInRequestDTO("CODE");

        when(activityRepository.findById(any())).thenReturn(Optional.of(activity));
        when(participantRepository.findByActivityAndUser(activity, user)).thenReturn(Optional.of(participant));

        assertThrows(ConflictException.class, () -> participationService.checkIn(activity.getId(), user, request));
    }

    @Test
    @DisplayName("E12: Deve lançar BadRequestException se atividade estiver concluída na inscrição")
    void subscribe_ShouldThrowBadRequest_WhenConcluded() {
        User user = User.builder().id(UUID.randomUUID()).build();
        Activity activity = Activity.builder().completedAt(LocalDateTime.now()).build();

        when(activityRepository.findById(any())).thenReturn(Optional.of(activity));

        assertThrows(BadRequestException.class, () -> participationService.subscribe(UUID.randomUUID(), user));
    }

    @Test
    @DisplayName("E18: Deve lançar BadRequestException se tentar cancelar inscrição após check-in")
    void unsubscribe_ShouldThrowBadRequest_WhenAlreadyConfirmed() {
        User user = User.builder().id(UUID.randomUUID()).build();
        Activity activity = Activity.builder().id(UUID.randomUUID()).build();
        ActivityParticipant participant = ActivityParticipant.builder().confirmedAt(LocalDateTime.now()).build();

        when(activityRepository.findById(any())).thenReturn(Optional.of(activity));
        when(participantRepository.findByActivityAndUser(activity, user)).thenReturn(Optional.of(participant));

        assertThrows(BadRequestException.class, () -> participationService.unsubscribe(activity.getId(), user));
    }
}
