package it.unicam.hackhub;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:rest-test",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ApiTest {
    @Autowired MockMvc api;
    @Autowired ObjectMapper json;

    @Test
    void autenticazioneERevoca() throws Exception {
        api.perform(get("/api/hackathon")).andExpect(status().isOk());
        api.perform(get("/api/utenti")).andExpect(status().isUnauthorized());
        api.perform(post("/api/auth/registrazione").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome":"Ada","cognome":"Rossi","nickname":"ada","email":"ada@example.org","password":"demo-password"}
                """)).andExpect(status().isCreated()).andExpect(jsonPath("$.passwordHash").doesNotExist());
        var login = api.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"ada@example.org","password":"demo-password"}
                """)).andExpect(status().isOk()).andReturn().getResponse();
        org.junit.jupiter.api.Assertions.assertTrue(json.readTree(login.getContentAsString())
                .at("/ruoli/staff").isArray());
        String bearer = "Bearer " + json.readTree(login.getContentAsString()).get("token").asText();
        api.perform(get("/api/hackathon").header("Authorization", bearer)).andExpect(status().isOk());
        api.perform(get("/api/demo/orologio").header("Authorization", bearer)).andExpect(status().isNotFound());
        api.perform(post("/api/team").header("Authorization", bearer).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Ada\",\"utenteId\":123}")).andExpect(status().isBadRequest());
        api.perform(post("/api/team").header("Authorization", bearer).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Ada\"}")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.membri[0].ruolo").value("LEADER"));
        api.perform(post("/api/auth/logout").header("Authorization", bearer)).andExpect(status().isNoContent());
        api.perform(get("/api/team").header("Authorization", bearer)).andExpect(status().isUnauthorized());
    }
}
