package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    private EquipeRepository equipeRepository;

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private EquipeServiceImpl equipeService;

    // Built with the no-args constructor on purpose: the @Builder on the entities
    // does not honour the "= new ArrayList<>()" initializers, so builder-made
    // entities would have null collections.
    private Equipe equipe(Long id, String nom, String specialite) {
        Equipe e = new Equipe();
        e.setId(id);
        e.setNom(nom);
        e.setSpecialite(specialite);
        return e;
    }

    private Entreprise entreprise(Long id, String nom) {
        Entreprise e = new Entreprise();
        e.setId(id);
        e.setNom(nom);
        return e;
    }

    private Projet projet(Long id, String sujet) {
        Projet p = new Projet();
        p.setId(id);
        p.setSujet(sujet);
        return p;
    }

    // ---------- CRUD ----------

    @Test
    @DisplayName("addEquipe saves the equipe and returns the saved entity")
    void addEquipe_savesAndReturns() {
        Equipe toSave = equipe(null, "Alpha", "Backend");
        Equipe saved = equipe(1L, "Alpha", "Backend");
        when(equipeRepository.save(toSave)).thenReturn(saved);

        Equipe result = equipeService.addEquipe(toSave);

        assertThat(result).isSameAs(saved);
        verify(equipeRepository).save(toSave);
    }

    @Test
    @DisplayName("updateEquipe saves the modified entity")
    void updateEquipe_savesAndReturns() {
        Equipe modified = equipe(1L, "Alpha", "Frontend");
        when(equipeRepository.save(modified)).thenReturn(modified);

        Equipe result = equipeService.updateEquipe(modified);

        assertThat(result.getSpecialite()).isEqualTo("Frontend");
        verify(equipeRepository).save(modified);
    }

    @Test
    @DisplayName("deleteEquipe delegates to deleteById")
    void deleteEquipe_delegatesToRepository() {
        equipeService.deleteEquipe(4L);

        verify(equipeRepository).deleteById(4L);
    }

    @Test
    @DisplayName("getEquipeById returns the entity when it exists")
    void getEquipeById_found() {
        Equipe existing = equipe(2L, "Beta", "QA");
        when(equipeRepository.findById(2L)).thenReturn(Optional.of(existing));

        assertThat(equipeService.getEquipeById(2L)).isSameAs(existing);
    }

    @Test
    @DisplayName("getEquipeById returns null when the id is unknown")
    void getEquipeById_notFound() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(equipeService.getEquipeById(99L)).isNull();
    }

    @Test
    @DisplayName("getAllEquipes returns everything the repository returns")
    void getAllEquipes_returnsAll() {
        List<Equipe> all = List.of(equipe(1L, "A", "x"), equipe(2L, "B", "y"));
        when(equipeRepository.findAll()).thenReturn(all);

        assertThat(equipeService.getAllEquipes()).containsExactlyElementsOf(all);
    }

    // ---------- queries ----------

    @Test
    @DisplayName("getEquipesByEntreprise queries the repository with the entreprise id")
    void getEquipesByEntreprise_delegatesWithId() {
        List<Equipe> equipes = List.of(equipe(1L, "A", "x"), equipe(2L, "B", "y"));
        when(equipeRepository.findByEntrepriseId(10L)).thenReturn(equipes);

        List<Equipe> result = equipeService.getEquipesByEntreprise(10L);

        assertThat(result).containsExactlyElementsOf(equipes);
        verify(equipeRepository).findByEntrepriseId(10L);
    }

    @Test
    @DisplayName("getEquipesByEntreprise returns an empty list when the entreprise has no equipe")
    void getEquipesByEntreprise_empty() {
        when(equipeRepository.findByEntrepriseId(10L)).thenReturn(List.of());

        assertThat(equipeService.getEquipesByEntreprise(10L)).isEmpty();
    }

    // ---------- assignments ----------

    @Test
    @DisplayName("assignEquipeToEntreprise sets the entreprise on the equipe and saves it")
    void assignEquipeToEntreprise_linksAndSaves() {
        Equipe equipe = equipe(1L, "Alpha", "Backend");
        Entreprise entreprise = entreprise(10L, "Esprit");
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(10L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = equipeService.assignEquipeToEntreprise(1L, 10L);

        assertThat(result.getEntreprise()).isSameAs(entreprise);
        verify(equipeRepository).save(equipe);
    }

    @Test
    @DisplayName("assignEquipeToEntreprise replaces a previously assigned entreprise")
    void assignEquipeToEntreprise_replacesPreviousEntreprise() {
        Equipe equipe = equipe(1L, "Alpha", "Backend");
        equipe.setEntreprise(entreprise(5L, "Old"));
        Entreprise newOne = entreprise(10L, "New");
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(10L)).thenReturn(Optional.of(newOne));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = equipeService.assignEquipeToEntreprise(1L, 10L);

        assertThat(result.getEntreprise()).isSameAs(newOne);
    }

    @Test
    @DisplayName("assignEquipeToEntreprise answers 404 and saves nothing when the equipe is unknown")
    void assignEquipeToEntreprise_unknownEquipe() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipeService.assignEquipeToEntreprise(1L, 10L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        verify(equipeRepository, never()).save(any(Equipe.class));
    }

    @Test
    @DisplayName("assignEquipeToEntreprise answers 404 and saves nothing when the entreprise is unknown")
    void assignEquipeToEntreprise_unknownEntreprise() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe(1L, "Alpha", "Backend")));
        when(entrepriseRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipeService.assignEquipeToEntreprise(1L, 10L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        verify(equipeRepository, never()).save(any(Equipe.class));
    }

    @Test
    @DisplayName("assignEquipeToProjet answers 404 and saves nothing when the equipe is unknown")
    void assignEquipeToProjet_unknownEquipe() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipeService.assignEquipeToProjet(1L, 20L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        verify(equipeRepository, never()).save(any(Equipe.class));
    }

    @Test
    @DisplayName("assignEquipeToProjet answers 404 and does not touch the equipe when the projet is unknown")
    void assignEquipeToProjet_unknownProjet() {
        Equipe equipe = equipe(1L, "Alpha", "Backend");
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(20L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipeService.assignEquipeToProjet(1L, 20L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        assertThat(equipe.getProjets()).isEmpty();
        verify(equipeRepository, never()).save(any(Equipe.class));
    }

    @Test
    @DisplayName("assignEquipeToProjet adds the projet to the equipe and saves it")
    void assignEquipeToProjet_addsAndSaves() {
        Equipe equipe = equipe(1L, "Alpha", "Backend");
        Projet projet = projet(20L, "Portail RH");
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(20L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = equipeService.assignEquipeToProjet(1L, 20L);

        assertThat(result.getProjets()).containsExactly(projet);
        verify(equipeRepository).save(equipe);
    }

    @Test
    @DisplayName("assignEquipeToProjet keeps the projets already assigned to the equipe")
    void assignEquipeToProjet_keepsExistingProjets() {
        Projet existing = projet(19L, "Existing");
        Projet added = projet(20L, "Added");
        Equipe equipe = equipe(1L, "Alpha", "Backend");
        equipe.getProjets().add(existing);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(20L)).thenReturn(Optional.of(added));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = equipeService.assignEquipeToProjet(1L, 20L);

        assertThat(result.getProjets()).containsExactly(existing, added);
    }
}
