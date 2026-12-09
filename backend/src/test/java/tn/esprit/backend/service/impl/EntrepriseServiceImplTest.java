package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @InjectMocks
    private EntrepriseServiceImpl entrepriseService;

    private Entreprise entreprise(Long id, String nom, String adresse) {
        Entreprise e = new Entreprise();
        e.setId(id);
        e.setNom(nom);
        e.setAdresse(adresse);
        return e;
    }

    @Test
    @DisplayName("addEntreprise saves the entreprise and returns the saved entity")
    void addEntreprise_savesAndReturns() {
        Entreprise toSave = entreprise(null, "Esprit", "Ariana");
        Entreprise saved = entreprise(1L, "Esprit", "Ariana");
        when(entrepriseRepository.save(toSave)).thenReturn(saved);

        Entreprise result = entrepriseService.addEntreprise(toSave);

        assertThat(result).isSameAs(saved);
        assertThat(result.getId()).isEqualTo(1L);
        verify(entrepriseRepository).save(toSave);
    }

    @Test
    @DisplayName("updateEntreprise saves the modified entity")
    void updateEntreprise_savesAndReturns() {
        Entreprise modified = entreprise(1L, "Esprit School", "Ghazela");
        when(entrepriseRepository.save(modified)).thenReturn(modified);

        Entreprise result = entrepriseService.updateEntreprise(modified);

        assertThat(result.getNom()).isEqualTo("Esprit School");
        assertThat(result.getAdresse()).isEqualTo("Ghazela");
        verify(entrepriseRepository).save(modified);
    }

    @Test
    @DisplayName("deleteEntreprise delegates to deleteById")
    void deleteEntreprise_delegatesToRepository() {
        entrepriseService.deleteEntreprise(5L);

        verify(entrepriseRepository).deleteById(5L);
    }

    @Test
    @DisplayName("getEntrepriseById returns the entity when it exists")
    void getEntrepriseById_found() {
        Entreprise existing = entreprise(2L, "Vermeg", "Lac 2");
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(existing));

        Entreprise result = entrepriseService.getEntrepriseById(2L);

        assertThat(result).isSameAs(existing);
    }

    @Test
    @DisplayName("getEntrepriseById returns null when the id is unknown")
    void getEntrepriseById_notFound() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(entrepriseService.getEntrepriseById(99L)).isNull();
    }

    @Test
    @DisplayName("getAllEntreprises returns everything the repository returns")
    void getAllEntreprises_returnsAll() {
        List<Entreprise> all = List.of(
                entreprise(1L, "A", "addr A"),
                entreprise(2L, "B", "addr B"));
        when(entrepriseRepository.findAll()).thenReturn(all);

        List<Entreprise> result = entrepriseService.getAllEntreprises();

        assertThat(result).containsExactlyElementsOf(all);
    }

    @Test
    @DisplayName("getAllEntreprises returns an empty list when there is no data")
    void getAllEntreprises_empty() {
        when(entrepriseRepository.findAll()).thenReturn(List.of());

        assertThat(entrepriseService.getAllEntreprises()).isEmpty();
    }
}
