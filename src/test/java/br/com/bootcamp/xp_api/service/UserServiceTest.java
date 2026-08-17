package br.com.bootcamp.xp_api.service;

import br.com.bootcamp.xp_api.dto.UserUpdateDTO;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.exception.ConflictException;
import br.com.bootcamp.xp_api.repository.UserAchievementRepository;
import br.com.bootcamp.xp_api.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserAchievementRepository userAchievementRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("E3: Deve lançar ConflictException se o novo e-mail já pertencer a outro usuário")
    void updateProfile_ShouldThrowConflict_WhenEmailBelongsToOther() {
        User user = User.builder().id(UUID.randomUUID()).email("old@test.com").build();
        UserUpdateDTO request = new UserUpdateDTO("New Name", "other@test.com", "password");

        when(userRepository.existsByEmail("other@test.com")).thenReturn(true);

        assertThrows(ConflictException.class, () -> userService.updateProfile(user, request));
    }

    @Test
    @DisplayName("Deve atualizar perfil com sucesso")
    void updateProfile_ShouldUpdateFields_WhenValid() {
        User user = User.builder().id(UUID.randomUUID()).email("old@test.com").build();
        UserUpdateDTO request = new UserUpdateDTO("New Name", "new@test.com", "password");

        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("hashed");

        userService.updateProfile(user, request);

        assertEquals("New Name", user.getName());
        assertEquals("new@test.com", user.getEmail());
        verify(userRepository, times(1)).save(user);
    }
}
