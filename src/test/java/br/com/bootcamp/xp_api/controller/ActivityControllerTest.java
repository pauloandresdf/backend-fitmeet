package br.com.bootcamp.xp_api.controller;

import br.com.bootcamp.xp_api.repository.UserRepository;
import br.com.bootcamp.xp_api.service.ActivityService;
import br.com.bootcamp.xp_api.service.JwtService;
import br.com.bootcamp.xp_api.service.ParticipationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ActivityController.class)
@AutoConfigureMockMvc(addFilters = false)
class ActivityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ActivityService activityService;

    @MockitoBean
    private ParticipationService participationService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    @DisplayName("Deve listar atividades disponíveis")
    void list_ShouldReturnActivities() throws Exception {
        when(activityService.listActivities(any(), any(), any())).thenReturn(List.of());

        mockMvc.perform(get("/activities"))
                .andExpect(status().isOk());
    }
}
