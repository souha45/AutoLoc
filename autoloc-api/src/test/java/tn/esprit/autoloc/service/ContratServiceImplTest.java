package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContratServiceImplTest {

    @Mock
    private IContratRepository repository;

    private ContratServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ContratServiceImpl(repository);
    }

    @Test
    void getEntityName_retourneContrat() {
        assertEquals("Contrat", service.getEntityName());
    }

    @Test
    void getId_retourneIdContrat() {
        Contrat c = new Contrat();
        c.setIdContrat(5L);
        assertEquals(5L, service.getId(c));
    }

    @Test
    void setFields_copieSansEcraserLId() {
        Contrat source = new Contrat();
        source.setIdContrat(1L);
        Contrat target = new Contrat();
        target.setIdContrat(99L);

        service.setFields(source, target);

        assertEquals(99L, target.getIdContrat());
    }

    @Test
    void check_nullRetourneFalse() {
        assertFalse(service.check(null, true));
    }

    @Test
    void findContratsAnneeEnCours_retourneContratsDeLAnneeCourante() {
        int annee = LocalDate.now(ZoneId.of("Africa/Tunis")).getYear();
        LocalDate debut = LocalDate.of(annee, 1, 1);
        LocalDate fin = LocalDate.of(annee, 12, 31);
        Contrat c = new Contrat();
        c.setIdContrat(1L);
        c.setDateSignature(LocalDate.of(annee, 6, 15));
        c.setMontantTotal(new BigDecimal("450.00"));
        c.setValide(true);
        when(repository.findByDateSignatureBetween(debut, fin)).thenReturn(List.of(c));

        List<Contrat> result = service.findContratsAnneeEnCours();

        assertEquals(1, result.size());
        assertSame(c, result.get(0));
        verify(repository).findByDateSignatureBetween(debut, fin);
    }
}