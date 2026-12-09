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
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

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
class ProjetControllerTest {

    @Mock
    private IProjetService projetService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProjetController(projetService)).build();
    }

    private Projet projet(Long id, String sujet) {
        Projet p = new Projet();
        p.setId(id);
        p.setSujet(sujet);
        return p;
    }

    @Test
    @DisplayName("POST /projet/add binds the JSON body and returns the saved projet")
    void add() throws Exception {
        when(projetService.addProjet(any(Projet.class))).thenReturn(projet(1L, "Gestion de stock"));

        mockMvc.perform(post("/projet/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sujet\":\"Gestion de stock\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sujet").value("Gestion de stock"));

        ArgumentCaptor<Projet> captor = ArgumentCaptor.forClass(Projet.class);
        verify(projetService).addProjet(captor.capture());
        assertThat(captor.getValue().getSujet()).isEqualTo("Gestion de stock");
    }

    @Test
    @DisplayName("PUT /projet/update binds the JSON body and returns the updated projet")
    void update() throws Exception {
        when(projetService.updateProjet(any(Projet.class))).thenReturn(projet(1L, "Nouveau sujet"));

        mockMvc.perform(put("/projet/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"sujet\":\"Nouveau sujet\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("Nouveau sujet"));

        ArgumentCaptor<Projet> captor = ArgumentCaptor.forClass(Projet.class);
        verify(projetService).updateProjet(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("DELETE /projet/delete/{id} delegates to the service with the path id")
    void delete_() throws Exception {
        mockMvc.perform(delete("/projet/delete/7"))
                .andExpect(status().isOk());

        verify(projetService).deleteProjet(7L);
    }

    @Test
    @DisplayName("GET /projet/get/{id} returns the projet")
    void getById() throws Exception {
        when(projetService.getProjetById(3L)).thenReturn(projet(3L, "Portail RH"));

        mockMvc.perform(get("/projet/get/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.sujet").value("Portail RH"));
    }

    @Test
    @DisplayName("GET /projet/get/{id} rejects a non-numeric id with 400")
    void getById_invalidId() throws Exception {
        mockMvc.perform(get("/projet/get/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /projet/all returns the list as a JSON array")
    void getAll() throws Exception {
        when(projetService.getAllProjets()).thenReturn(List.of(projet(1L, "P1"), projet(2L, "P2")));

        mockMvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].sujet").value("P1"))
                .andExpect(jsonPath("$[1].sujet").value("P2"));
    }

    @Test
    @DisplayName("GET /projet/all returns an empty JSON array when there is no data")
    void getAll_empty() throws Exception {
        when(projetService.getAllProjets()).thenReturn(List.of());

        mockMvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("the equipes and projetsDetailles collections are not serialized (@JsonIgnore)")
    void relationsAreNotSerialized() throws Exception {
        when(projetService.getProjetById(1L)).thenReturn(projet(1L, "P1"));

        mockMvc.perform(get("/projet/get/1"))
                .andExpect(jsonPath("$.equipes").doesNotExist())
                .andExpect(jsonPath("$.projetsDetailles").doesNotExist());
    }
}
