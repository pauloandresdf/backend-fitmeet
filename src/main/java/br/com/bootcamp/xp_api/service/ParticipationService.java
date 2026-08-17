package br.com.bootcamp.xp_api.service;

import br.com.bootcamp.xp_api.dto.CheckInRequestDTO;
import br.com.bootcamp.xp_api.entity.Activity;
import br.com.bootcamp.xp_api.entity.ActivityParticipant;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.exception.BadRequestException;
import br.com.bootcamp.xp_api.exception.ConflictException;
import br.com.bootcamp.xp_api.exception.NotFoundException;
import br.com.bootcamp.xp_api.repository.ActivityParticipantRepository;
import br.com.bootcamp.xp_api.repository.ActivityRepository;
import br.com.bootcamp.xp_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ParticipationService {

    private final ActivityRepository activityRepository;
    private final ActivityParticipantRepository participantRepository;
    private final UserRepository userRepository;
    private final GamificationService gamificationService;

    @Transactional
    public void subscribe(UUID activityId, User user) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new NotFoundException("Atividade não encontrada."));

        // Atividade deletada não pode receber inscrições
        if (activity.getDeletedAt() != null) {
            throw new BadRequestException("Atividade não encontrada.");
        }

        // E12: Não deve ser possível se inscrever em atividade concluída
        if (activity.getCompletedAt() != null) {
            throw new BadRequestException("Não é possível se inscrever em uma atividade concluída.");
        }

        // E8: Impedir criador de se inscrever
        if (activity.getCreator().getId().equals(user.getId())) {
            throw new BadRequestException("O criador da atividade não pode se inscrever como um participante.");
        }

        // E7: Usuário não pode se inscrever mais de uma vez
        if (participantRepository.existsByActivityAndUser(activity, user)) {
            throw new ConflictException("Você já se registrou nesta atividade.");
        }

        ActivityParticipant participant = ActivityParticipant.builder()
                .activity(activity)
                .user(user)
                .approved(!activity.getIsPrivate()) // Auto-approve se for pública
                .build();

        participantRepository.save(participant);
    }

    @Transactional
    public void unsubscribe(UUID activityId, User user) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new NotFoundException("Atividade não encontrada."));

        ActivityParticipant participant = participantRepository.findByActivityAndUser(activity, user)
                .orElseThrow(() -> new NotFoundException("Inscrição não encontrada."));

        // E18: Não pode desinscrever após check-in
        if (participant.getConfirmedAt() != null) {
            throw new BadRequestException("Não é possível cancelar sua inscrição, pois sua presença já foi confirmada.");
        }

        participantRepository.delete(participant);
    }

    @Transactional
    public void approveParticipation(UUID activityId, UUID userId, User creator) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new NotFoundException("Atividade não encontrada."));

        // E16: Apenas o criador pode aprovar
        if (!activity.getCreator().getId().equals(creator.getId())) {
            throw new BadRequestException("Apenas o criador da atividade pode aprovar ou negar participantes.");
        }

        User participantUser = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Participante não encontrado."));

        ActivityParticipant participant = participantRepository.findByActivityAndUser(activity, participantUser)
                .orElseThrow(() -> new NotFoundException("Inscrição não encontrada."));

        participant.setApproved(true);
        participantRepository.save(participant);
    }

    @Transactional
    public void checkIn(UUID activityId, User user, CheckInRequestDTO request) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new NotFoundException("Atividade não encontrada."));

        // E13: Check-in em atividade concluída
        if (activity.getCompletedAt() != null) {
            throw new BadRequestException("Não é possível confirmar presença em uma atividade concluída.");
        }

        // E10: Código de confirmação idêntico
        if (!activity.getConfirmationCode().equals(request.confirmationCode())) {
            throw new BadRequestException("Código de confirmação incorreto.");
        }

        ActivityParticipant participant = participantRepository.findByActivityAndUser(activity, user)
                .orElseThrow(() -> new NotFoundException("Usuário não está inscrito nesta atividade."));

        // E9: Apenas aprovados
        if (!participant.isApproved()) {
            throw new BadRequestException("Apenas participantes aprovados na atividade podem fazer check-in.");
        }

        // E11: Bloquear check-in duplo
        if (participant.getConfirmedAt() != null) {
            throw new ConflictException("Você já confirmou sua participação nesta atividade.");
        }

        participant.setConfirmedAt(LocalDateTime.now());
        participantRepository.save(participant);

        // Gamificação
        gamificationService.addXp(user, 100); // Participante
        gamificationService.addXp(activity.getCreator(), 50); // Criador
        gamificationService.grantAchievement(user, "Primeiro Check-in", "Realizou seu primeiro check-in em uma atividade");
    }
}
