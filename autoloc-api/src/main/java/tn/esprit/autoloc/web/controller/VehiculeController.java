package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeMapper;

import java.util.List;

@Tag(name = "Vehicules", description = "Gestion des véhicules")
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;

    @Operation(summary = "Lister les véhicules")
    @GetMapping
    public List<VehiculeDTO> findAll() {
        return vehiculeMapper.toDtoList(vehiculeService.findAll());
    }

    @Operation(summary = "Consulter un véhicule")
    @GetMapping("/{id}")
    public VehiculeDTO findById(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.findById(id));
    }

    @Operation(summary = "Créer un véhicule")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO create(@Valid @RequestBody VehiculeDTO dto) {
        Vehicule saved = vehiculeService.create(vehiculeMapper.fromDto(dto));
        return vehiculeMapper.toDto(saved);
    }

    @Operation(summary = "Modifier un véhicule")
    @PutMapping("/{id}")
    public VehiculeDTO update(@PathVariable Long id, @Valid @RequestBody VehiculeDTO dto) {
        Vehicule updated = vehiculeService.update(id, vehiculeMapper.fromDto(dto));
        return vehiculeMapper.toDto(updated);
    }

    @Operation(summary = "Supprimer un véhicule")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }



    @PutMapping("/desaffecte/{id}")
    public VehiculeDTO desaffecte(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.desaffecte(id));
    }
    @PutMapping("/affecte/{id}/{idAgence}")
    public VehiculeDTO affecte(@PathVariable Long id, @PathVariable Long idAgence) {
        return vehiculeMapper.toDto(vehiculeService.affecte(id, idAgence));
    }

    @PutMapping("/{id}/equipements/{idEquipement}")
    public VehiculeDTO affecteEquipement(@PathVariable Long id, @PathVariable Long idEquipement) {
        return vehiculeMapper.toDto(vehiculeService.affecteEquipement(id, idEquipement));
    }

    @PostMapping("/getByTarifJournalier")
    public List<VehiculeDTO> getByTarifJournalier(@RequestParam double tarifJournalier) {
        return vehiculeMapper.toListDto(vehiculeService.getByTarifJournalier(tarifJournalier));
    }

    @Operation(summary = "Rechercher un véhicule par immatriculation")
    @GetMapping("/immatriculation")
    public VehiculeDTO findByImmatriculation(@RequestParam String immatriculation) {
        return vehiculeMapper.toDto(vehiculeService.findByImmatriculation(immatriculation));
    }

    @Operation(summary = "Lister les véhicules selon l'effectif minimum de l'agence")
    @GetMapping("/agence-effectif")
    public List<VehiculeDTO> findByAgenceEffectifMin(@RequestParam Integer effectif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByAgenceEffectifMin(effectif));
    }

    @Operation(summary = "Lister les marques de véhicules")
    @GetMapping("/marques")
    public List<String> findAllMarques() {
        return vehiculeService.findAllMarques();
    }

    @Operation(summary = "Lister les véhicules dont le tarif dépasse la moyenne (ordre décroissant)")
    @GetMapping("/tarif-superieur-moyenne")
    public List<VehiculeDTO> findByTarifJournalierSuperieurMoyenne() {
        return vehiculeMapper.toDtoList(vehiculeService.findByTarifJournalierSuperieurMoyenne());
    }

    @Operation(summary = "Créer un véhicule par défaut avec la date en cours dans l'immatriculation")
    @PostMapping("/default")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO createDefault() {
        return vehiculeMapper.toDto(vehiculeService.createDefault());
    }

}