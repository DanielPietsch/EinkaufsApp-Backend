package Webtech.EinkaufsApp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {
    private static final String LINA = "{\"username\":\"lina\",\"password\":\"einkaufen123\"}";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private AuthService service;

    @Test
    void registerShouldReturn201AndToken() throws Exception {
        when(service.register(any())).thenReturn(new AuthResponse("lina", "abc"));
        mockMvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON).content(LINA))
                .andExpect(status().isCreated())
                .andExpect(content().json("{\"username\":\"lina\",\"token\":\"abc\"}"));
    }

    @Test
    void registerWithoutNameShouldReturn400() throws Exception {
        mockMvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\" \",\"password\":\"einkaufen123\"}"))
                .andExpect(status().isBadRequest());
        verify(service, never()).register(any());
    }

    @Test
    void loginShouldReturn200AndToken() throws Exception {
        when(service.login(any())).thenReturn(new AuthResponse("lina", "abc"));
        mockMvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content(LINA))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"token\":\"abc\"}"));
    }

    @Test
    void loginWithWrongPasswordShouldReturn401() throws Exception {
        when(service.login(any())).thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        mockMvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content(LINA))
                .andExpect(status().isUnauthorized());
    }
}
