package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class EquipeControllerTest {

    @Mock
    private IEquipeService equipeService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new EquipeController(equipeService)).build();
    }

    private Equipe equipe(Long id, String nom, String specialite) {
        Equipe e = new Equipe();
        e.setId(id);
        e.setNom(nom);
        e.setSpecialite(specialite);
        return e;
    }

    @Test
    @DisplayName("POST /equipe/add binds the JSON body and returns the saved equipe")
    void add() throws Exception {
        when(equipeService.addEquipe(any(Equipe.class))).thenReturn(equipe(1L, "Alpha", "Backend"));

        mockMvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Alpha\",\"specialite\":\"Backend\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Alpha"))
                .andExpect(jsonPath("$.specialite").value("Backend"));

        ArgumentCaptor<Equipe> captor = ArgumentCaptor.forClass(Equipe.class);
        verify(equipeService).addEquipe(captor.capture());
        assertThat(captor.getValue().getNom()).isEqualTo("Alpha");
        assertThat(captor.getValue().getSpecialite()).isEqualTo("Backend");
    }

    @Test
    @DisplayName("POST /equipe/add binds a nested entreprise reference")
    void add_withNestedEntreprise() throws Exception {
        when(equipeService.addEquipe(any(Equipe.class))).thenReturn(equipe(1L, "Alpha", "Backend"));

        mockMvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Alpha\",\"specialite\":\"Backend\",\"entreprise\":{\"id\":10}}"))
                .andExpect(status().isOk());

        ArgumentCaptor<Equipe> captor = ArgumentCaptor.forClass(Equipe.class);
        verify(equipeService).addEquipe(captor.capture());
        Entreprise bound = captor.getValue().getEntreprise();
        assertThat(bound).isNotNull();
        assertThat(bound.getId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("PUT /equipe/update binds the JSON body and returns the updated equipe")
    void update() throws Exception {
        when(equipeService.updateEquipe(any(Equipe.class))).thenReturn(equipe(1L, "Alpha", "Frontend"));

        mockMvc.perform(put("/equipe/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nom\":\"Alpha\",\"specialite\":\"Frontend\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specialite").value("Frontend"));

        ArgumentCaptor<Equipe> captor = ArgumentCaptor.forClass(Equipe.class);
        verify(equipeService).updateEquipe(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("DELETE /equipe/delete/{id} delegates to the service with the path id")
    void delete_() throws Exception {
        mockMvc.perform(delete("/equipe/delete/4"))
                .andExpect(status().isOk());

        verify(equipeService).deleteEquipe(4L);
    }

    @Test
    @DisplayName("GET /equipe/get/{id} returns the equipe")
    void getById() throws Exception {
        when(equipeService.getEquipeById(2L)).thenReturn(equipe(2L, "Beta", "QA"));

        mockMvc.perform(get("/equipe/get/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nom").value("Beta"));
    }

    @Test
    @DisplayName("GET /equipe/get/{id} rejects a non-numeric id with 400")
    void getById_invalidId() throws Exception {
        mockMvc.perform(get("/equipe/get/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /equipe/all returns the list as a JSON array")
    void getAll() throws Exception {
        when(equipeService.getAllEquipes()).thenReturn(List.of(equipe(1L, "A", "x"), equipe(2L, "B", "y")));

        mockMvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nom").value("A"))
                .andExpect(jsonPath("$[1].nom").value("B"));
    }

    @Test
    @DisplayName("GET /equipe/by-entreprise/{id} passes the entreprise id to the service")
    void getByEntreprise() throws Exception {
        when(equipeService.getEquipesByEntreprise(10L)).thenReturn(List.of(equipe(1L, "A", "x")));

        mockMvc.perform(get("/equipe/by-entreprise/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("A"));

        verify(equipeService).getEquipesByEntreprise(10L);
    }

    @Test
    @DisplayName("PUT /equipe/assign-entreprise/{equipeId}/{entrepriseId} passes both ids in order")
    void assignToEntreprise() throws Exception {
        Equipe linked = equipe(1L, "Alpha", "Backend");
        Entreprise entreprise = new Entreprise();
        entreprise.setId(10L);
        entreprise.setNom("Esprit");
        linked.setEntreprise(entreprise);
        when(equipeService.assignEquipeToEntreprise(1L, 10L)).thenReturn(linked);

        mockMvc.perform(put("/equipe/assign-entreprise/1/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.entreprise.id").value(10))
                .andExpect(jsonPath("$.entreprise.nom").value("Esprit"));

        verify(equipeService).assignEquipeToEntreprise(1L, 10L);
    }

    @Test
    @DisplayName("PUT /equipe/assign-projet/{equipeId}/{projetId} passes both ids in order")
    void assignToProjet() throws Exception {
        when(equipeService.assignEquipeToProjet(1L, 20L)).thenReturn(equipe(1L, "Alpha", "Backend"));

        mockMvc.perform(put("/equipe/assign-projet/1/20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                // projets is @JsonIgnore, so the relation is never leaked in the response
                .andExpect(jsonPath("$.projets").doesNotExist());

        verify(equipeService).assignEquipeToProjet(1L, 20L);
    }
}
