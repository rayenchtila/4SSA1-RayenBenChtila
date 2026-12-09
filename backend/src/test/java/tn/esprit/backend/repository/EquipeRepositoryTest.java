package tn.esprit.backend.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EquipeRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private EquipeRepository equipeRepository;

    private Entreprise persistEntreprise(String nom) {
        Entreprise e = new Entreprise();
        e.setNom(nom);
        e.setAdresse("addr " + nom);
        return em.persistAndFlush(e);
    }

    private Equipe persistEquipe(String nom, Entreprise entreprise) {
        Equipe e = new Equipe();
        e.setNom(nom);
        e.setSpecialite("spec " + nom);
        e.setEntreprise(entreprise);
        return em.persistAndFlush(e);
    }

    @Test
    @DisplayName("findByEntrepriseId returns only the equipes of the given entreprise")
    void findByEntrepriseId_filtersOnEntreprise() {
        Entreprise esprit = persistEntreprise("Esprit");
        Entreprise vermeg = persistEntreprise("Vermeg");
        persistEquipe("Alpha", esprit);
        persistEquipe("Beta", esprit);
        persistEquipe("Gamma", vermeg);

        List<Equipe> result = equipeRepository.findByEntrepriseId(esprit.getId());

        assertThat(result).extracting(Equipe::getNom).containsExactlyInAnyOrder("Alpha", "Beta");
    }

    @Test
    @DisplayName("findByEntrepriseId returns an empty list for an entreprise without equipe")
    void findByEntrepriseId_emptyWhenNoEquipe() {
        Entreprise empty = persistEntreprise("Empty");
        persistEquipe("Orphan", persistEntreprise("Other"));

        assertThat(equipeRepository.findByEntrepriseId(empty.getId())).isEmpty();
    }

    @Test
    @DisplayName("findByEntrepriseId ignores equipes that have no entreprise")
    void findByEntrepriseId_ignoresEquipesWithoutEntreprise() {
        Entreprise esprit = persistEntreprise("Esprit");
        persistEquipe("Alpha", esprit);
        persistEquipe("Free", null);

        assertThat(equipeRepository.findByEntrepriseId(esprit.getId()))
                .extracting(Equipe::getNom).containsExactly("Alpha");
    }

    @Test
    @DisplayName("the equipe <-> projet many-to-many link is persisted and reloaded")
    void projetsLink_isPersisted() {
        Projet p1 = new Projet();
        p1.setSujet("P1");
        Projet p2 = new Projet();
        p2.setSujet("P2");
        em.persist(p1);
        em.persist(p2);

        Equipe equipe = new Equipe();
        equipe.setNom("Alpha");
        equipe.getProjets().add(p1);
        equipe.getProjets().add(p2);
        Long id = em.persistAndFlush(equipe).getId();
        em.clear();

        Equipe reloaded = equipeRepository.findById(id).orElseThrow();

        assertThat(reloaded.getProjets()).extracting(Projet::getSujet).containsExactlyInAnyOrder("P1", "P2");
    }

    @Test
    @DisplayName("deleteById removes the equipe")
    void deleteById_removes() {
        Equipe saved = persistEquipe("Alpha", null);

        equipeRepository.deleteById(saved.getId());
        em.flush();

        assertThat(equipeRepository.findById(saved.getId())).isEmpty();
    }
}
