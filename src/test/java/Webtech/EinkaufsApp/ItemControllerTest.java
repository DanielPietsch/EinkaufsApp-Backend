package Webtech.EinkaufsApp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static
        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static
        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static
        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static
        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static
        org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static
        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ItemController.class)
@Import(SecurityConfig.class)
@WithMockUser("lina")
class ItemControllerTest {
    @Autowired
    private MockMvc mockMvc;
    // Mock statt echtem Service
    @MockitoBean
    private ItemService service;

    @Test
    void getItemsShouldReturnItemsAsJson() throws Exception {
        var milch = new Item("Milch", false);
        milch.setId(1L);
        when(service.getAll("lina")).thenReturn(List.of(milch));
        mockMvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))

                .andExpect(content().string(containsString("\"name\":\"Milch\"")));
    }

    @Test
    void postItemShouldReturn201AndSavedItem() throws Exception {
        var saved = new Item("Butter", false);
        saved.setId(5L);
        when(service.save(any(Item.class), eq("lina"))).thenReturn(saved);
        mockMvc.perform(post("/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Butter\",\"done\":false}"))
                .andExpect(status().isCreated())
                .andExpect(content().string(containsString("\"id\":5")));
    }

    @Test
    void postItemWithOnlyNameShouldUseDefaults() throws Exception {
        // Der Mock gibt das empfangene Item einfach zurück
        when(service.save(any(Item.class), eq("lina"))).thenAnswer(invocation ->
                invocation.getArgument(0));
        mockMvc.perform(post("/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Milch\"}"))
                .andExpect(status().isCreated())

                .andExpect(content().string(containsString("\"quantity\":1")))

                .andExpect(content().string(containsString("\"category\":\"Sonstiges\"")))

                .andExpect(content().string(containsString("\"done\":false")));
    }

    @Test
    void postItemWithEmptyNameShouldReturn400() throws Exception {
        mockMvc.perform(post("/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"done\":false}"))
                .andExpect(status().isBadRequest());
        verify(service, never()).save(any(), any());
    }

    @Test
    void postItemWithQuantityZeroShouldReturn400() throws Exception {
        mockMvc.perform(post("/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Milch\",\"quantity\":0,\"done\":false}"))
                .andExpect(status().isBadRequest());
        verify(service, never()).save(any(), any());
    }

    @Test
    void putItemShouldReturnUpdatedItem() throws Exception {
        var updated = new Item("Milch", true);
        updated.setId(1L);
        when(service.update(eq(1L), any(Item.class), eq("lina"))).thenReturn(updated);
        mockMvc.perform(put("/items/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Milch\",\"quantity\":1,\"category\":\"Sonstiges\",\"done\":true}"))
                .andExpect(status().isOk())

                .andExpect(content().string(containsString("\"done\":true")));
    }

    @Test
    void putItemWithEmptyNameShouldReturn400() throws Exception {
        mockMvc.perform(put("/items/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"done\":true}"))
                .andExpect(status().isBadRequest());
        verify(service, never()).update(any(), any(), any());
    }

    @Test
    void putUnknownItemShouldReturn404() throws Exception {
        when(service.update(eq(99L), any(Item.class), eq("lina")))
                .thenThrow(new
                        ResponseStatusException(HttpStatus.NOT_FOUND));
        mockMvc.perform(put("/items/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Milch\",\"done\":true}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteItemShouldReturn204() throws Exception {
        mockMvc.perform(delete("/items/1"))
                .andExpect(status().isNoContent());
        verify(service).delete(1L, "lina");
    }

    @Test
    void deleteUnknownItemShouldReturn404() throws Exception {
        doThrow(new
                ResponseStatusException(HttpStatus.NOT_FOUND)).when(service).delete(99L, "lina");
        mockMvc.perform(delete("/items/99"))
                .andExpect(status().isNotFound());
    }
}
