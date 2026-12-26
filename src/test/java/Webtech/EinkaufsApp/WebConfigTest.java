package Webtech.EinkaufsApp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prüft die CORS-Regeln aus WebConfig. Vor POST, PUT und DELETE fragt der Browser per OPTIONS,
// ob die Seite, von der der Aufruf kommt (Origin), die API benutzen darf.
@WebMvcTest(ItemController.class)
@Import(SecurityConfig.class)
class WebConfigTest {
    @Autowired
    private MockMvc mockMvc;
    // Der Controller braucht einen Service, ein Mock reicht
    @MockitoBean
    private ItemService service;

    @Test
    void corsShouldAllowFrontendOnRender() throws Exception {
        mockMvc.perform(options("/items/1")
                        .header("Origin", "https://einkaufsapp-frontend.onrender.com")
                        .header("Access-Control-Request-Method", "PUT"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin",
                        "https://einkaufsapp-frontend.onrender.com"));
    }

    @Test
    void corsShouldRejectOtherOrigins() throws Exception {
        mockMvc.perform(options("/items")
                        .header("Origin", "https://example.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}