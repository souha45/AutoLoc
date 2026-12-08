package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.dto.EmployeMapper;

import java.util.List;

@Tag(name = "Employes", description = "Gestion des employés")
@RestController
@RequestMapping("/employes")
@RequiredArgsConstructor
public class EmployeController {

    private final IEmployeService employeService;
    private final EmployeMapper employeMapper;

    @Operation(summary = "Lister les employés")
    @GetMapping
    public List<EmployeDTO> findAll() {
        return employeMapper.toDtoList(employeService.findAll());
    }

    @Operation(summary = "Consulter un employé")
    @GetMapping("/{id}")
    public EmployeDTO findById(@PathVariable Long id) {
        return employeMapper.toDto(employeService.findById(id));
    }

    @Operation(summary = "Créer un employé")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeDTO create(@Valid @RequestBody EmployeDTO dto) {
        Employe saved = employeService.create(employeMapper.fromDto(dto));
        return employeMapper.toDto(saved);
    }

    @Operation(summary = "Modifier un employé")
    @PutMapping("/{id}")
    public EmployeDTO update(@PathVariable Long id, @Valid @RequestBody EmployeDTO dto) {
        Employe updated = employeService.update(id, employeMapper.fromDto(dto));
        return employeMapper.toDto(updated);
    }

    @Operation(summary = "Supprimer un employé")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        employeService.deleteById(id);
    }
}