package br.com.bootcamp.xp_api.controller;

import br.com.bootcamp.xp_api.dto.*;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.service.PreferenceService;
import br.com.bootcamp.xp_api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/user")
@Tag(name = "User", description = "Endpoints de gerenciamento de perfil do usuário")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;
    private final PreferenceService preferenceService;

    @GetMapping
    @Operation(summary = "Retorna dados do perfil do usuário autenticado")
    public ResponseEntity<UserResponseDTO> getMe(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(userService.getUserData(user));
    }

    @PutMapping
    @Operation(summary = "Atualiza dados básicos do usuário (Nome, E-mail, Senha)")
    public ResponseEntity<Void> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestBody @Valid UserUpdateDTO request) {
        userService.updateProfile(user, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(summary = "Desativa a conta do usuário (Soft Delete)")
    public ResponseEntity<Void> deactivateUser(@AuthenticationPrincipal User user) {
        userService.deactivateUser(user);
        return ResponseEntity.noContent().build();
    }

    @PutMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Atualiza a foto de perfil do usuário")
    public ResponseEntity<Void> updateAvatar(
            @AuthenticationPrincipal User user,
            @RequestParam("file") MultipartFile file) {
        userService.updateAvatar(user, file);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/preferences")
    @Operation(summary = "Lista os interesses (ActivityTypes) do usuário")
    public ResponseEntity<List<PreferenceResponseDTO>> getPreferences(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(preferenceService.getUserPreferences(user));
    }

    @PostMapping("/preferences/define")
    @Operation(summary = "Define os novos interesses do usuário")
    public ResponseEntity<Void> definePreferences(
            @AuthenticationPrincipal User user,
            @RequestBody PreferenceDefineDTO request) {
        preferenceService.definePreferences(user, request);
        return ResponseEntity.noContent().build();
    }
}
