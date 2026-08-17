package br.com.bootcamp.xp_api.controller;

import br.com.bootcamp.xp_api.dto.UserResponseDTO;
import br.com.bootcamp.xp_api.repository.UserRepository;
import br.com.bootcamp.xp_api.service.JwtService;
import br.com.bootcamp.xp_api.service.PreferenceService;
import br.com.bootcamp.xp_api.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private PreferenceService preferenceService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    @DisplayName("Deve retornar dados do usuário logado")
    void getMe_ShouldReturnUserProfile() throws Exception {
        UserResponseDTO response = new UserResponseDTO(UUID.randomUUID(), "Name", "test@test.com", "123", "url", 0, 1, List.of());

        // Note: No need to mock security filter anymore as addFilters = false
        when(userService.getUserData(any())).thenReturn(response);

        mockMvc.perform(get("/user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@test.com"));
    }
}
