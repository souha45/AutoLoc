package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.AgenceLoggerReporter;
import tn.esprit.autoloc.web.dto.AgenceVehiculeCountDTO;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTest {

    @Mock
    private IAgenceRepository repository;

    @Mock
    private IEmployeService employeService;

    private AgenceServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AgenceServiceImpl(repository, employeService);
    }

    private Agence agenceValide() {
        Agence a = new Agence();
        a.setNom("Agence Tunis");
        a.setTelephone("71123456");
        a.setVille("Tunis");
        a.setAdresse("1 Rue Hedi");
        return a;
    }

    @Test
    void getEntityName_getId() {
        Agence a = new Agence();
        a.setIdAgence(4L);
        assertEquals("Agence", service.getEntityName());
        assertEquals(4L, service.getId(a));
    }

    @Test
    void setFields_copieLesQuatreChamps() {
        Agence source = agenceValide();
        Agence target = new Agence();

        service.setFields(source, target);

        assertEquals("Agence Tunis", target.getNom());
        assertEquals("71123456", target.getTelephone());
        assertEquals("Tunis", target.getVille());
        assertEquals("1 Rue Hedi", target.getAdresse());
    }

    @Test
    void check_valide_retourneTrue() {
        assertTrue(service.check(agenceValide(), true));
    }

    @Test
    void check_nomVide_retourneFalse() {
        Agence a = agenceValide();
        a.setNom("");
        assertFalse(service.check(a, true));
    }

    @Test
    void check_telephoneNull_retourneFalse() {
        Agence a = agenceValide();
        a.setTelephone(null);
        assertFalse(service.check(a, true));
    }

    @Test
    void hasVehicules_retourneFalse() {
        assertFalse(service.hasVehicules(1L));
    }

    @Test
    void updateAvecEmployes_creeLesEmployesEtMetAJourLEffectif() {
        Agence existante = agenceValide();
        existante.setIdAgence(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existante));
        when(repository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));

        Agence nouvelle = agenceValide();
        nouvelle.setNom("Agence Sfax");
        Employe e1 = new Employe();
        e1.setIdEmploye(10L);
        Employe e2 = new Employe();
        e2.setIdEmploye(11L);
        nouvelle.addEmploye(e1);
        nouvelle.addEmploye(e2);

        Agence result = service.updateAvecEmployes(1L, nouvelle);

        assertEquals("Agence Sfax", result.getNom());
        assertEquals(2, result.getEffectif());
        verify(employeService).create(e1);
        verify(employeService).create(e2);
    }

    @Test
    void updateAvecEmployes_agenceAbsente_leveResourceNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        Agence a = agenceValide();

        assertThrows(ResourceNotFoundException.class, () -> service.updateAvecEmployes(1L, a));
        verifyNoInteractions(employeService);
    }

    @Test
    void findAllWithVehiculeCount_retourneAgencesAvecNombreVehicules() {
        List<AgenceVehiculeCountDTO> dtos = List.of(
                new AgenceVehiculeCountDTO(1L, "Agence Tunis", 5L),
                new AgenceVehiculeCountDTO(2L, "Agence Sfax", 0L)
        );
        when(repository.findAllWithVehiculeCount()).thenReturn(dtos);

        List<AgenceVehiculeCountDTO> result = service.findAllWithVehiculeCount();

        assertEquals(2, result.size());
        assertEquals("Agence Tunis", result.get(0).nom());
        assertEquals(5L, result.get(0).nombreVehicules());
        assertEquals(0L, result.get(1).nombreVehicules());
    }

    @Test
    void findAllWithEmployeCount_retourneAgencesAvecEffectifEtNbEmployes() {
        List<AgenceVehiculeCountDTO> dtos = List.of(
                new AgenceVehiculeCountDTO(1L, "Agence Tunis", 3, 3L),
                new AgenceVehiculeCountDTO(2L, "Agence Sfax", 2, 0L)
        );
        when(repository.findAllWithEmployeCount()).thenReturn(dtos);

        List<AgenceVehiculeCountDTO> result = service.findAllWithEmployeCount();

        assertEquals(2, result.size());
        assertEquals(3, result.get(0).effectif());
        assertEquals(3L, result.get(0).nbEmployes());
        assertEquals(2, result.get(1).effectif());
        assertEquals(0L, result.get(1).nbEmployes());
    }

    @Test
    void checkEffectif_signaleIncoherenceEtConformite() {
        when(repository.findAllWithEmployeCount()).thenReturn(List.of(
                new AgenceVehiculeCountDTO(1L, "Agence Tunis", 3, 3L),
                new AgenceVehiculeCountDTO(2L, "Agence Sfax", 2, 1L)
        ));

        Logger julLogger = Logger.getLogger(AgenceLoggerReporter.class.getName());
        List<String> messages = new ArrayList<>();
        Handler handler = new Handler() {
            @Override
            public void publish(LogRecord logRecord) {
                messages.add(logRecord.getMessage());
            }

            @Override
            public void flush() {
                // rien à vider
            }

            @Override
            public void close() {
                // rien à fermer
            }
        };
        julLogger.addHandler(handler);
        try {
            service.checkEffectif();
        } finally {
            julLogger.removeHandler(handler);
        }

        verify(repository).findAllWithEmployeCount();
        assertEquals(3, messages.size());
        assertTrue(messages.get(0).contains("Vérification de l'effectif"));
        assertTrue(messages.get(1).contains("conforme"));
        assertTrue(messages.get(2).contains("Alerte effectif"));
    }
}