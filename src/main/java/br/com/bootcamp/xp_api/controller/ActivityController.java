package br.com.bootcamp.xp_api.controller;

import br.com.bootcamp.xp_api.dto.ActivityRequestDTO;
import br.com.bootcamp.xp_api.dto.ActivityResponseDTO;
import br.com.bootcamp.xp_api.dto.CheckInRequestDTO;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.service.ActivityService;
import br.com.bootcamp.xp_api.service.ParticipationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/activities")
@Tag(name = "Activities", description = "Gerenciamento de atividades, inscrições e check-in")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ActivityController {

    private final ActivityService activityService;
    private final ParticipationService participationService;

    @GetMapping
    @Operation(summary = "Lista atividades disponíveis com filtros opcionais (título, tipo) e prioridade para interesses")
    public ResponseEntity<List<ActivityResponseDTO>> list(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) UUID activityTypeId) {
        return ResponseEntity.ok(activityService.listActivities(user, title, activityTypeId));
    }

    @GetMapping("/user/creator/all")
    @Operation(summary = "Lista todas as atividades criadas pelo usuário autenticado")
    public ResponseEntity<List<ActivityResponseDTO>> listByCreator(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(activityService.listActivitiesByCreator(user));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova atividade")
    public ResponseEntity<ActivityResponseDTO> create(
            @AuthenticationPrincipal User user,
            @RequestBody @Valid ActivityRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(activityService.createActivity(user, request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma atividade existente (apenas criador)")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user,
            @RequestBody @Valid ActivityRequestDTO request) {
        activityService.updateActivity(id, user, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma atividade (Soft Delete, apenas criador)")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        activityService.deleteActivity(id, user);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/conclude")
    @Operation(summary = "Conclui uma atividade (apenas criador)")
    public ResponseEntity<Void> conclude(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        activityService.concludeActivity(id, user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/subscribe")
    @Operation(summary = "Inscreve o usuário em uma atividade")
    public ResponseEntity<Void> subscribe(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        participationService.subscribe(id, user);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{id}/unsubscribe")
    @Operation(summary = "Cancela a inscrição em uma atividade (antes do check-in)")
    public ResponseEntity<Void> unsubscribe(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        participationService.unsubscribe(id, user);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/approve/{userId}")
    @Operation(summary = "Aprova a participação de um usuário (em atividades privadas, apenas criador)")
    public ResponseEntity<Void> approve(
            @PathVariable UUID id,
            @PathVariable UUID userId,
            @AuthenticationPrincipal User user) {
        participationService.approveParticipation(id, userId, user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/check-in")
    @Operation(summary = "Realiza o check-in na atividade usando o código de confirmação")
    public ResponseEntity<Void> checkIn(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user,
            @RequestBody @Valid CheckInRequestDTO request) {
        participationService.checkIn(id, user, request);
        return ResponseEntity.noContent().build();
    }
}
