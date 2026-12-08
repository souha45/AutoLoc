package tn.esprit.autoloc.service;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class ContratServiceImpl extends GenericServiceImpl<Contrat, Long> implements IContratService {

    private static final ZoneId ZONE = ZoneId.of("Africa/Tunis");

    private final IContratRepository contratRepository;

    public ContratServiceImpl(IContratRepository repository) {
        super(repository);
        this.contratRepository = repository;
    }

    @Override protected String getEntityName() { return "Contrat"; }
    @Override protected Long getId(Contrat e) { return e.getIdContrat(); }
    @Override protected void setFields(Contrat source, Contrat target) {
        BeanUtils.copyProperties(source, target, "idContrat");
    }
    @Override public boolean check(Contrat e, boolean isNew) {
        return e != null;
    }

    @Override
    public List<Contrat> findContratsAnneeEnCours() {
        int annee = LocalDate.now(ZONE).getYear();
        return contratRepository.findByDateSignatureBetween(
                LocalDate.of(annee, 1, 1),
                LocalDate.of(annee, 12, 31)
        );
    }
}
