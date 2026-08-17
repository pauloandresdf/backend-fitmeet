package br.com.bootcamp.xp_api.controller;

import br.com.bootcamp.xp_api.dto.AuthResponseDTO;
import br.com.bootcamp.xp_api.dto.LoginRequestDTO;
import br.com.bootcamp.xp_api.dto.RegisterRequestDTO;
import br.com.bootcamp.xp_api.repository.UserRepository;
import br.com.bootcamp.xp_api.service.AuthService;
import br.com.bootcamp.xp_api.service.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;


    @Test
    @DisplayName("Deve registrar um usuário com sucesso (201 Created)")
    void register_ShouldReturnCreated() throws Exception {
        RegisterRequestDTO request = new RegisterRequestDTO("User", "test@test.com", "12345678901", "password");
        doNothing().when(authService).register(any(RegisterRequestDTO.class));

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Deve realizar login com sucesso (200 OK)")
    void signIn_ShouldReturnToken() throws Exception {
        LoginRequestDTO request = new LoginRequestDTO("test@test.com", "password");
        AuthResponseDTO response = new AuthResponseDTO("valid-token");
        
        when(authService.login(any(LoginRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/auth/sign-in")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("valid-token"));
    }
}
