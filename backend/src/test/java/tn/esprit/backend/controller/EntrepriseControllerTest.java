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
import tn.esprit.backend.service.IEntrepriseService;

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
class EntrepriseControllerTest {

    @Mock
    private IEntrepriseService entrepriseService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new EntrepriseController(entrepriseService)).build();
    }

    private Entreprise entreprise(Long id, String nom, String adresse) {
        Entreprise e = new Entreprise();
        e.setId(id);
        e.setNom(nom);
        e.setAdresse(adresse);
        return e;
    }

    @Test
    @DisplayName("POST /entreprise/add binds the JSON body and returns the saved entreprise")
    void add() throws Exception {
        when(entrepriseService.addEntreprise(any(Entreprise.class)))
                .thenReturn(entreprise(1L, "Esprit", "Ariana"));

        mockMvc.perform(post("/entreprise/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Esprit\",\"adresse\":\"Ariana\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Esprit"))
                .andExpect(jsonPath("$.adresse").value("Ariana"));

        ArgumentCaptor<Entreprise> captor = ArgumentCaptor.forClass(Entreprise.class);
        verify(entrepriseService).addEntreprise(captor.capture());
        assertThat(captor.getValue().getNom()).isEqualTo("Esprit");
        assertThat(captor.getValue().getAdresse()).isEqualTo("Ariana");
    }

    @Test
    @DisplayName("PUT /entreprise/update binds the JSON body and returns the updated entreprise")
    void update() throws Exception {
        when(entrepriseService.updateEntreprise(any(Entreprise.class)))
                .thenReturn(entreprise(1L, "Esprit School", "Ghazela"));

        mockMvc.perform(put("/entreprise/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nom\":\"Esprit School\",\"adresse\":\"Ghazela\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Esprit School"));

        ArgumentCaptor<Entreprise> captor = ArgumentCaptor.forClass(Entreprise.class);
        verify(entrepriseService).updateEntreprise(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("DELETE /entreprise/delete/{id} delegates to the service with the path id")
    void delete_() throws Exception {
        mockMvc.perform(delete("/entreprise/delete/5"))
                .andExpect(status().isOk());

        verify(entrepriseService).deleteEntreprise(5L);
    }

    @Test
    @DisplayName("GET /entreprise/get/{id} returns the entreprise")
    void getById() throws Exception {
        when(entrepriseService.getEntrepriseById(2L)).thenReturn(entreprise(2L, "Vermeg", "Lac 2"));

        mockMvc.perform(get("/entreprise/get/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nom").value("Vermeg"));
    }

    @Test
    @DisplayName("GET /entreprise/get/{id} rejects a non-numeric id with 400")
    void getById_invalidId() throws Exception {
        mockMvc.perform(get("/entreprise/get/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /entreprise/all returns the list as a JSON array")
    void getAll() throws Exception {
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(
                entreprise(1L, "A", "addr A"),
                entreprise(2L, "B", "addr B")));

        mockMvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nom").value("A"))
                .andExpect(jsonPath("$[1].nom").value("B"));
    }

    @Test
    @DisplayName("GET /entreprise/all returns an empty JSON array when there is no data")
    void getAll_empty() throws Exception {
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of());

        mockMvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("the equipes collection is not serialized (@JsonIgnore)")
    void equipesAreNotSerialized() throws Exception {
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(entreprise(1L, "A", "addr"));

        mockMvc.perform(get("/entreprise/get/1"))
                .andExpect(jsonPath("$.equipes").doesNotExist());
    }
}
