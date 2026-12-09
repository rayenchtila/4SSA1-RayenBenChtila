package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetServiceImpl projetService;

    private Projet projet(Long id, String sujet) {
        Projet p = new Projet();
        p.setId(id);
        p.setSujet(sujet);
        return p;
    }

    @Test
    @DisplayName("addProjet saves the projet and returns the saved entity")
    void addProjet_savesAndReturns() {
        Projet toSave = projet(null, "Gestion de stock");
        Projet saved = projet(1L, "Gestion de stock");
        when(projetRepository.save(toSave)).thenReturn(saved);

        Projet result = projetService.addProjet(toSave);

        assertThat(result).isSameAs(saved);
        assertThat(result.getId()).isEqualTo(1L);
        verify(projetRepository).save(toSave);
    }

    @Test
    @DisplayName("updateProjet saves the modified entity")
    void updateProjet_savesAndReturns() {
        Projet modified = projet(1L, "Nouveau sujet");
        when(projetRepository.save(modified)).thenReturn(modified);

        Projet result = projetService.updateProjet(modified);

        assertThat(result.getSujet()).isEqualTo("Nouveau sujet");
        verify(projetRepository).save(modified);
    }

    @Test
    @DisplayName("deleteProjet delegates to deleteById")
    void deleteProjet_delegatesToRepository() {
        projetService.deleteProjet(7L);

        verify(projetRepository).deleteById(7L);
    }

    @Test
    @DisplayName("getProjetById returns the entity when it exists")
    void getProjetById_found() {
        Projet existing = projet(3L, "Portail RH");
        when(projetRepository.findById(3L)).thenReturn(Optional.of(existing));

        assertThat(projetService.getProjetById(3L)).isSameAs(existing);
    }

    @Test
    @DisplayName("getProjetById returns null when the id is unknown")
    void getProjetById_notFound() {
        when(projetRepository.findById(404L)).thenReturn(Optional.empty());

        assertThat(projetService.getProjetById(404L)).isNull();
    }

    @Test
    @DisplayName("getAllProjets returns everything the repository returns")
    void getAllProjets_returnsAll() {
        List<Projet> all = List.of(projet(1L, "P1"), projet(2L, "P2"));
        when(projetRepository.findAll()).thenReturn(all);

        assertThat(projetService.getAllProjets()).containsExactlyElementsOf(all);
    }

    @Test
    @DisplayName("getAllProjets returns an empty list when there is no data")
    void getAllProjets_empty() {
        when(projetRepository.findAll()).thenReturn(List.of());

        assertThat(projetService.getAllProjets()).isEmpty();
    }
}
