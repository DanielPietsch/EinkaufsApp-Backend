package Webtech.EinkaufsApp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
@WithMockUser("lina")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Mock statt echtem Service
    @MockitoBean
    private ProductService service;

    @Test
    void getProductShouldReturnNameAndCategoryAsJson() throws Exception {
        when(service.find("4008400402222")).thenReturn(new Product("Nutella", "Vorrat"));
        mockMvc.perform(get("/products/4008400402222"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"name\":\"Nutella\",\"category\":\"Vorrat\"}"));
    }

    @Test
    void getProductWithInvalidBarcodeShouldReturn400() throws Exception {
        mockMvc.perform(get("/products/12ab"))
                .andExpect(status().isBadRequest());
        verify(service, never()).find(any());
    }

    @Test
    void getUnknownProductShouldReturn404() throws Exception {
        when(service.find("00000000"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        mockMvc.perform(get("/products/00000000"))
                .andExpect(status().isNotFound());
    }
}
