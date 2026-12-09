package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceVehiculeCountDTO;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceMapper;

import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;
    private final AgenceMapper agenceMapper;

    @GetMapping
    public List<AgenceDTO> findAll() {
        return agenceMapper.toDtoList(agenceService.findAll());
    }

    @GetMapping("/{id}")
    public AgenceDTO findById(@PathVariable Long id) {
        return agenceMapper.toDto(agenceService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceDTO create(@Valid @RequestBody AgenceDTO dto) {
        Agence saved = agenceService.create(agenceMapper.fromDto(dto));
        return agenceMapper.toDto(saved);
    }

    @PutMapping("/{id}")
    public AgenceDTO update(@PathVariable Long id, @Valid @RequestBody AgenceDTO dto) {
        Agence updated = agenceService.update(id, agenceMapper.fromDto(dto));
        return agenceMapper.toDto(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        agenceService.deleteById(id);
    }

    @PutMapping("/{id}/employes")
    public AgenceDTO updateAvecEmployes(@PathVariable Long id, @Valid @RequestBody AgenceDTO dto) {
        Agence updated = agenceService.updateAvecEmployes(id, agenceMapper.fromDto(dto));
        return agenceMapper.toDto(updated);
    }

    @PostMapping("/findByNom")
    public AgenceDTO findByNom(@RequestParam String nom) {
        return agenceMapper.toDto(agenceService.findByNom(nom));
    }

    @PostMapping("/findByAdresseContaining")   // bonus : GET, pas POST
    public List<AgenceDTO> findByAdresseContaining(@RequestParam String adresse) {
        return agenceMapper.toDtoList(agenceService.findByAdresseContaining(adresse));   // ✅
    }

    @GetMapping("/vehicules-count")
    public List<AgenceVehiculeCountDTO> findAllWithVehiculeCount() {
        return agenceService.findAllWithVehiculeCount();
    }

    @GetMapping("/employes-count")
    public List<AgenceVehiculeCountDTO> findAllWithEmployeCount() {
        return agenceService.findAllWithEmployeCount();
    }
}