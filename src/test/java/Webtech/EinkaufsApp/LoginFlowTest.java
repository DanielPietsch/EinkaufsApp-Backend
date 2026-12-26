package Webtech.EinkaufsApp;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Der ganze Weg ohne Mocks: zwei Konten, echte Token und die H2-Datenbank
@SpringBootTest
@AutoConfigureMockMvc
class LoginFlowTest {
    @Autowired
    private MockMvc mockMvc;

    // Legt ein Konto an und gibt den Authorization-Header zurück
    private String register(String username) throws Exception {
        String json = mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"einkaufen123\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(json, "$.token");
    }

    @Test
    void accountsShouldOnlySeeAndChangeTheirOwnItems() throws Exception {
        String lina = register("lina");
        String ali = register("ali");

        // Lina legt einen Artikel an. Der Besitzer im JSON wird ignoriert, es zählt das Token.
        String milk = mockMvc.perform(post("/items").header("Authorization", lina)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Milch\",\"owner\":\"ali\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.owner").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(milk, "$.id");

        // Ali sieht ihn nicht und kann ihn weder ändern noch löschen
        mockMvc.perform(get("/items").header("Authorization", ali))
                .andExpect(content().json("[]"));
        mockMvc.perform(put("/items/" + id).header("Authorization", ali)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bier\",\"done\":true}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/items/" + id).header("Authorization", ali))
                .andExpect(status().isNotFound());

        // Bei Lina steht er unverändert in der Liste, und sie darf ihn löschen
        mockMvc.perform(get("/items").header("Authorization", lina))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Milch"));
        mockMvc.perform(delete("/items/" + id).header("Authorization", lina))
                .andExpect(status().isNoContent());
    }
}
