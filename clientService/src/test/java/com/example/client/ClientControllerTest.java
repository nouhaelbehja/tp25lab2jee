package com.example.client;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClientControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ClientRepository repository;

    @BeforeEach
    void vider() {
        repository.deleteAll();
    }

    private ResultActions creer(String email, String telephone) throws Exception {
        return mvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON).content("""
                {"nom":"Alami","prenom":"Sara","age":24,"email":"%s","telephone":"%s",
                 "ville":"Marrakech","categorie":"VIP","dateInscription":"1999-01-01"}
                """.formatted(email, telephone)));
    }

    @Test
    void creationAvecLesChampsAjoutesEtDateFixeeParLeServeur() throws Exception {
        creer("sara@example.com", "0612345678")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.categorie").value("VIP"))
                .andExpect(jsonPath("$.dateInscription").value(LocalDate.now().toString()));
        mvc.perform(get("/api/clients").param("ville", "marrakech"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void donneesInvalidesRefusees() throws Exception {
        creer("pas-un-email", "0612345678").andExpect(status().isBadRequest());
        creer("sara@example.com", "123").andExpect(status().isBadRequest());
    }

    @Test
    void emailEnDoubleRefuse() throws Exception {
        creer("sara@example.com", "0612345678").andExpect(status().isCreated());
        creer("sara@example.com", "0612345678").andExpect(status().isConflict());
    }

    @Test
    void clientInconnu() throws Exception {
        mvc.perform(get("/api/clients/999999")).andExpect(status().isNotFound());
    }
}
