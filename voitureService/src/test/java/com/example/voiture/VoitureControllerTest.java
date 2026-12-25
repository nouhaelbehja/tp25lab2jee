package com.example.voiture;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VoitureControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private VoitureRepository repository;

    @MockBean
    private ClientApi clientApi;

    @BeforeEach
    void preparer() {
        repository.deleteAll();
        when(clientApi.trouver(1L))
                .thenReturn(new ClientDto(1L, "Alami", "Sara", "sara@example.com", "Marrakech", "VIP"));
    }

    private ResultActions creer(long clientId, int kilometrage) throws Exception {
        return mvc.perform(post("/api/voitures").contentType(MediaType.APPLICATION_JSON).content("""
                {"marque":"Dacia","matricule":"12345-A-26","model":"Duster","clientId":%d,
                 "couleur":"Gris","carburant":"HYBRIDE","kilometrage":%d,"prixJour":350.00}
                """.formatted(clientId, kilometrage)));
    }

    @Test
    void creationEnrichieAvecLeClient() throws Exception {
        creer(1, 12000).andExpect(status().isCreated())
                .andExpect(jsonPath("$.voiture.carburant").value("HYBRIDE"))
                .andExpect(jsonPath("$.voiture.prixJour").value(350.0))
                .andExpect(jsonPath("$.client.nom").value("Alami"));
    }

    @Test
    void kilometrageNegatifRefuse() throws Exception {
        creer(1, -5).andExpect(status().isBadRequest());
    }

    @Test
    void clientInexistantRefuse() throws Exception {
        when(clientApi.trouver(2L)).thenThrow(mock(FeignException.NotFound.class));
        creer(2, 0).andExpect(status().isBadRequest());
    }

    @Test
    void lectureToujoursPossibleSiServiceClientEstEnPanne() throws Exception {
        creer(1, 12000).andExpect(status().isCreated());
        when(clientApi.trouver(anyLong())).thenThrow(mock(FeignException.ServiceUnavailable.class));
        mvc.perform(get("/api/voitures")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].voiture.marque").value("Dacia"))
                .andExpect(jsonPath("$[0].client").doesNotExist());
    }
}
