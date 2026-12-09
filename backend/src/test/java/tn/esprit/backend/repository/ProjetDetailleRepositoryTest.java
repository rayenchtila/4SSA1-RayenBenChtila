package tn.esprit.backend.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProjetDetailleRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private ProjetDetailleRepository projetDetailleRepository;

    private Projet persistProjet(String sujet) {
        Projet p = new Projet();
        p.setSujet(sujet);
        return em.persistAndFlush(p);
    }

    private ProjetDetaille persistDetail(String description, Projet projet) {
        ProjetDetaille d = new ProjetDetaille();
        d.setDescription(description);
        d.setTechnologie("Java");
        d.setCoutProvisoire(1000.0);
        d.setDateDebut(LocalDate.of(2026, 1, 15));
        d.setProjet(projet);
        return em.persistAndFlush(d);
    }

    @Test
    @DisplayName("findByProjetId returns only the details of the given projet")
    void findByProjetId_filtersOnProjet() {
        Projet p1 = persistProjet("P1");
        Projet p2 = persistProjet("P2");
        persistDetail("d1", p1);
        persistDetail("d2", p1);
        persistDetail("d3", p2);

        List<ProjetDetaille> result = projetDetailleRepository.findByProjetId(p1.getId());

        assertThat(result).extracting(ProjetDetaille::getDescription).containsExactlyInAnyOrder("d1", "d2");
    }

    @Test
    @DisplayName("findByProjetId returns an empty list for a projet without detail")
    void findByProjetId_emptyWhenNoDetail() {
        Projet empty = persistProjet("Empty");
        persistDetail("d1", persistProjet("Other"));

        assertThat(projetDetailleRepository.findByProjetId(empty.getId())).isEmpty();
    }

    @Test
    @DisplayName("findByProjetId ignores details that are not linked to any projet")
    void findByProjetId_ignoresUnlinkedDetails() {
        Projet p1 = persistProjet("P1");
        persistDetail("linked", p1);
        persistDetail("unlinked", null);

        assertThat(projetDetailleRepository.findByProjetId(p1.getId()))
                .extracting(ProjetDetaille::getDescription).containsExactly("linked");
    }

    @Test
    @DisplayName("all fields, including the date and the cost, survive a save/reload round trip")
    void roundTrip_preservesFields() {
        Long id = persistDetail("API REST", persistProjet("P1")).getId();
        em.clear();

        ProjetDetaille reloaded = projetDetailleRepository.findById(id).orElseThrow();

        assertThat(reloaded.getDescription()).isEqualTo("API REST");
        assertThat(reloaded.getTechnologie()).isEqualTo("Java");
        assertThat(reloaded.getCoutProvisoire()).isEqualTo(1000.0);
        assertThat(reloaded.getDateDebut()).isEqualTo(LocalDate.of(2026, 1, 15));
    }
}
