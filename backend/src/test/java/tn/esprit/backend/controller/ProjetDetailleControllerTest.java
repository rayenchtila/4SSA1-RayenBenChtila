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
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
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
class ProjetDetailleControllerTest {

    @Mock
    private IProjetDetailleService projetDetailleService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProjetDetailleController(projetDetailleService)).build();
    }

    private ProjetDetaille detail(Long id, String description, String technologie, Double cout) {
        ProjetDetaille d = new ProjetDetaille();
        d.setId(id);
        d.setDescription(description);
        d.setTechnologie(technologie);
        d.setCoutProvisoire(cout);
        d.setDateDebut(LocalDate.of(2026, 1, 15));
        return d;
    }

    @Test
    @DisplayName("POST /projet-detaille/add keeps the project chosen in the form")
    void addBindsProjet() throws Exception {
        when(projetDetailleService.addProjetDetaille(any(ProjetDetaille.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/projet-detaille/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"API REST\",\"projet\":{\"id\":7}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projet.id").value(7));
    }

    @Test
    @DisplayName("POST /projet-detaille/add binds every field, including the ISO date")
    void add() throws Exception {
        when(projetDetailleService.addProjetDetaille(any(ProjetDetaille.class)))
                .thenReturn(detail(1L, "API REST", "Spring Boot", 12000.0));

        mockMvc.perform(post("/projet-detaille/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"API REST\",\"technologie\":\"Spring Boot\","
                                + "\"coutProvisoire\":12000.0,\"dateDebut\":\"2026-01-15\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("API REST"))
                .andExpect(jsonPath("$.technologie").value("Spring Boot"))
                .andExpect(jsonPath("$.coutProvisoire").value(12000.0))
                .andExpect(jsonPath("$.dateDebut").value("2026-01-15"));

        ArgumentCaptor<ProjetDetaille> captor = ArgumentCaptor.forClass(ProjetDetaille.class);
        verify(projetDetailleService).addProjetDetaille(captor.capture());
        ProjetDetaille bound = captor.getValue();
        assertThat(bound.getDescription()).isEqualTo("API REST");
        assertThat(bound.getTechnologie()).isEqualTo("Spring Boot");
        assertThat(bound.getCoutProvisoire()).isEqualTo(12000.0);
        assertThat(bound.getDateDebut()).isEqualTo(LocalDate.of(2026, 1, 15));
    }

    @Test
    @DisplayName("PUT /projet-detaille/update binds the JSON body and returns the updated entity")
    void update() throws Exception {
        when(projetDetailleService.updateProjetDetaille(any(ProjetDetaille.class)))
                .thenReturn(detail(1L, "API REST v2", "Spring Boot", 15000.0));

        mockMvc.perform(put("/projet-detaille/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"description\":\"API REST v2\",\"coutProvisoire\":15000.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("API REST v2"))
                .andExpect(jsonPath("$.coutProvisoire").value(15000.0));

        ArgumentCaptor<ProjetDetaille> captor = ArgumentCaptor.forClass(ProjetDetaille.class);
        verify(projetDetailleService).updateProjetDetaille(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("DELETE /projet-detaille/delete/{id} delegates to the service with the path id")
    void delete_() throws Exception {
        mockMvc.perform(delete("/projet-detaille/delete/8"))
                .andExpect(status().isOk());

        verify(projetDetailleService).deleteProjetDetaille(8L);
    }

    @Test
    @DisplayName("GET /projet-detaille/get/{id} returns the entity")
    void getById() throws Exception {
        when(projetDetailleService.getProjetDetailleById(2L))
                .thenReturn(detail(2L, "Front", "Angular", 8000.0));

        mockMvc.perform(get("/projet-detaille/get/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.technologie").value("Angular"));
    }

    @Test
    @DisplayName("GET /projet-detaille/get/{id} rejects a non-numeric id with 400")
    void getById_invalidId() throws Exception {
        mockMvc.perform(get("/projet-detaille/get/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /projet-detaille/all returns the list as a JSON array")
    void getAll() throws Exception {
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(List.of(
                detail(1L, "a", "java", 1.0),
                detail(2L, "b", "ts", 2.0)));

        mockMvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].description").value("a"))
                .andExpect(jsonPath("$[1].description").value("b"));
    }

    @Test
    @DisplayName("GET /projet-detaille/by-projet/{id} passes the projet id to the service")
    void getByProjet() throws Exception {
        when(projetDetailleService.getProjetDetaillesByProjet(30L))
                .thenReturn(List.of(detail(1L, "a", "java", 1.0)));

        mockMvc.perform(get("/projet-detaille/by-projet/30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].description").value("a"));

        verify(projetDetailleService).getProjetDetaillesByProjet(30L);
    }

    @Test
    @DisplayName("PUT /projet-detaille/assign-projet/{detailId}/{projetId} passes both ids in order")
    void assignToProjet() throws Exception {
        when(projetDetailleService.assignProjetDetailleToProjet(1L, 30L))
                .thenReturn(detail(1L, "API REST", "Spring Boot", 12000.0));

        mockMvc.perform(put("/projet-detaille/assign-projet/1/30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                // projet is @JsonIgnore on this entity
                .andExpect(jsonPath("$.projet").doesNotExist());

        verify(projetDetailleService).assignProjetDetailleToProjet(1L, 30L);
    }
}
