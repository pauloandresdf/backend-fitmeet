package br.com.bootcamp.xp_api.service;

import br.com.bootcamp.xp_api.dto.LoginRequestDTO;
import br.com.bootcamp.xp_api.dto.RegisterRequestDTO;
import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.exception.ConflictException;
import br.com.bootcamp.xp_api.exception.InvalidCredentialsException;
import br.com.bootcamp.xp_api.exception.NotFoundException;
import br.com.bootcamp.xp_api.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("E3: Deve lançar ConflictException se o e-mail ou CPF já existirem")
    void register_ShouldThrowConflict_WhenEmailOrCpfExists() {
        RegisterRequestDTO request = new RegisterRequestDTO("Name", "test@test.com", "12345678901", "password");
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThrows(ConflictException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve registrar usuário com sucesso")
    void register_ShouldSaveUser_WhenValidRequest() {
        RegisterRequestDTO request = new RegisterRequestDTO("Name", "test@test.com", "12345678901", "password");
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByCpf(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");

        authService.register(request);

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("E4: Deve lançar NotFoundException se o e-mail não existir no login")
    void login_ShouldThrowNotFound_WhenEmailDoesNotExist() {
        LoginRequestDTO request = new LoginRequestDTO("wrong@test.com", "password");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> authService.login(request));
    }

    @Test
    @DisplayName("E5: Deve lançar InvalidCredentialsException se a senha estiver incorreta")
    void login_ShouldThrowInvalidCredentials_WhenPasswordIsWrong() {
        LoginRequestDTO request = new LoginRequestDTO("test@test.com", "wrong");
        User user = User.builder().email("test@test.com").password("hashed").build();
        
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
    }
}
