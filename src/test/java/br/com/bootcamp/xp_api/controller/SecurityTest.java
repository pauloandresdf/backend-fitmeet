package br.com.bootcamp.xp_api.controller;

import br.com.bootcamp.xp_api.entity.User;
import br.com.bootcamp.xp_api.repository.UserRepository;
import br.com.bootcamp.xp_api.service.JwtService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    @DisplayName("E6: Deve retornar 403 se o usuário estiver desativado")
    void profile_ShouldReturn403_WhenUserDeactivated() throws Exception {
        User deactivatedUser = User.builder().email("test@test.com").deletedAt(LocalDateTime.now()).build();
        
        when(jwtService.validateToken(anyString())).thenReturn("test@test.com");
        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(deactivatedUser));

        mockMvc.perform(get("/user")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Usuário desativado."));
    }

    @Test
    @DisplayName("E19: Deve retornar 401 se o cabeçalho Authorization estiver ausente")
    void profile_ShouldReturn401_WhenTokenMissing() throws Exception {
        mockMvc.perform(get("/user"))
                .andExpect(status().isUnauthorized());
    }
}
