package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    private ProjetDetailleRepository projetDetailleRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetDetailleServiceImpl projetDetailleService;

    private ProjetDetaille detail(Long id, String description, String technologie, Double cout) {
        ProjetDetaille d = new ProjetDetaille();
        d.setId(id);
        d.setDescription(description);
        d.setTechnologie(technologie);
        d.setCoutProvisoire(cout);
        d.setDateDebut(LocalDate.of(2026, 1, 15));
        return d;
    }

    private Projet projet(Long id, String sujet) {
        Projet p = new Projet();
        p.setId(id);
        p.setSujet(sujet);
        return p;
    }

    // ---------- CRUD ----------

    @Test
    @DisplayName("addProjetDetaille saves the entity and returns the saved one")
    void addProjetDetaille_savesAndReturns() {
        ProjetDetaille toSave = detail(null, "API REST", "Spring Boot", 12000.0);
        ProjetDetaille saved = detail(1L, "API REST", "Spring Boot", 12000.0);
        when(projetDetailleRepository.save(toSave)).thenReturn(saved);

        ProjetDetaille result = projetDetailleService.addProjetDetaille(toSave);

        assertThat(result).isSameAs(saved);
        assertThat(result.getId()).isEqualTo(1L);
        verify(projetDetailleRepository).save(toSave);
    }

    @Test
    @DisplayName("updateProjetDetaille saves the modified entity")
    void updateProjetDetaille_savesAndReturns() {
        ProjetDetaille modified = detail(1L, "API REST v2", "Spring Boot", 15000.0);
        when(projetDetailleRepository.save(modified)).thenReturn(modified);

        ProjetDetaille result = projetDetailleService.updateProjetDetaille(modified);

        assertThat(result.getDescription()).isEqualTo("API REST v2");
        assertThat(result.getCoutProvisoire()).isEqualTo(15000.0);
        verify(projetDetailleRepository).save(modified);
    }

    @Test
    @DisplayName("deleteProjetDetaille delegates to deleteById")
    void deleteProjetDetaille_delegatesToRepository() {
        projetDetailleService.deleteProjetDetaille(8L);

        verify(projetDetailleRepository).deleteById(8L);
    }

    @Test
    @DisplayName("getProjetDetailleById returns the entity when it exists")
    void getProjetDetailleById_found() {
        ProjetDetaille existing = detail(2L, "Front", "Angular", 8000.0);
        when(projetDetailleRepository.findById(2L)).thenReturn(Optional.of(existing));

        assertThat(projetDetailleService.getProjetDetailleById(2L)).isSameAs(existing);
    }

    @Test
    @DisplayName("getProjetDetailleById returns null when the id is unknown")
    void getProjetDetailleById_notFound() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(projetDetailleService.getProjetDetailleById(99L)).isNull();
    }

    @Test
    @DisplayName("getAllProjetsDetailles returns everything the repository returns")
    void getAllProjetsDetailles_returnsAll() {
        List<ProjetDetaille> all = List.of(
                detail(1L, "a", "java", 1.0),
                detail(2L, "b", "ts", 2.0));
        when(projetDetailleRepository.findAll()).thenReturn(all);

        assertThat(projetDetailleService.getAllProjetsDetailles()).containsExactlyElementsOf(all);
    }

    // ---------- queries ----------

    @Test
    @DisplayName("getProjetDetaillesByProjet queries the repository with the projet id")
    void getProjetDetaillesByProjet_delegatesWithId() {
        List<ProjetDetaille> details = List.of(detail(1L, "a", "java", 1.0));
        when(projetDetailleRepository.findByProjetId(30L)).thenReturn(details);

        List<ProjetDetaille> result = projetDetailleService.getProjetDetaillesByProjet(30L);

        assertThat(result).containsExactlyElementsOf(details);
        verify(projetDetailleRepository).findByProjetId(30L);
    }

    @Test
    @DisplayName("getProjetDetaillesByProjet returns an empty list when the projet has no detail")
    void getProjetDetaillesByProjet_empty() {
        when(projetDetailleRepository.findByProjetId(30L)).thenReturn(List.of());

        assertThat(projetDetailleService.getProjetDetaillesByProjet(30L)).isEmpty();
    }

    // ---------- assignment ----------

    @Test
    @DisplayName("assignProjetDetailleToProjet sets the projet on the detail and saves it")
    void assignProjetDetailleToProjet_linksAndSaves() {
        ProjetDetaille detail = detail(1L, "API REST", "Spring Boot", 12000.0);
        Projet projet = projet(30L, "Portail RH");
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(30L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjetDetaille result = projetDetailleService.assignProjetDetailleToProjet(1L, 30L);

        assertThat(result.getProjet()).isSameAs(projet);
        verify(projetDetailleRepository).save(detail);
    }

    @Test
    @DisplayName("assignProjetDetailleToProjet answers 404 and saves nothing when the detail is unknown")
    void assignProjetDetailleToProjet_unknownDetail() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projetDetailleService.assignProjetDetailleToProjet(1L, 30L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        verify(projetDetailleRepository, never()).save(any(ProjetDetaille.class));
    }

    @Test
    @DisplayName("assignProjetDetailleToProjet answers 404 and saves nothing when the projet is unknown")
    void assignProjetDetailleToProjet_unknownProjet() {
        ProjetDetaille detail = detail(1L, "API REST", "Spring Boot", 12000.0);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(30L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projetDetailleService.assignProjetDetailleToProjet(1L, 30L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        assertThat(detail.getProjet()).isNull();
        verify(projetDetailleRepository, never()).save(any(ProjetDetaille.class));
    }

    @Test
    @DisplayName("assignProjetDetailleToProjet replaces a previously assigned projet")
    void assignProjetDetailleToProjet_replacesPreviousProjet() {
        ProjetDetaille detail = detail(1L, "API REST", "Spring Boot", 12000.0);
        detail.setProjet(projet(5L, "Old"));
        Projet newOne = projet(30L, "New");
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(30L)).thenReturn(Optional.of(newOne));
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjetDetaille result = projetDetailleService.assignProjetDetailleToProjet(1L, 30L);

        assertThat(result.getProjet()).isSameAs(newOne);
    }
}
