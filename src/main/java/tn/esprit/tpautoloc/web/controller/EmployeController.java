package tn.esprit.tpautoloc.web.controller;

import tn.esprit.tpautoloc.domain.enums.RoleEmploye;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tpautoloc.service.IEmployeService;
import tn.esprit.tpautoloc.web.dto.EmployeDTO;

import java.util.List;

@RestController
@RequestMapping("/employes")
@RequiredArgsConstructor
@Tag(name = "Employes", description = "Gestion des employés")
public class EmployeController {

    private final IEmployeService employeService;

    @GetMapping
    public ResponseEntity<List<EmployeDTO>> findAll() {
        return ResponseEntity.ok(employeService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(employeService.findById(id));
    }

    @PostMapping
    public ResponseEntity<EmployeDTO> create(@Valid @RequestBody EmployeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeDTO> update(@PathVariable Long id, @Valid @RequestBody EmployeDTO dto) {
        return ResponseEntity.ok(employeService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        employeService.deleteById(id);
    }

    // ---- Partie 1 : Affectation / Désaffectation ----

    @PutMapping("/{employeId}/affecter/{agenceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterAAgence(@PathVariable Long employeId, @PathVariable Long agenceId) {
        employeService.affecterEmployeAAgence(employeId, agenceId);
    }

    @PutMapping("/{employeId}/desaffecter")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desaffecterDeAgence(@PathVariable Long employeId) {
        employeService.desaffecterEmployeDeAgence(employeId);
    }

    // ---- Atelier 8 ----

    @GetMapping("/agence")
    public ResponseEntity<List<EmployeDTO>> findByAgenceNom(@RequestParam String nomAgence) {
        return ResponseEntity.ok(employeService.findByAgenceNom(nomAgence));
    }

    @GetMapping("/recherche")
    public ResponseEntity<List<EmployeDTO>> findByAgenceAndRole(
            @RequestParam Long agenceId, @RequestParam RoleEmploye role) {
        return ResponseEntity.ok(employeService.findByAgenceAndRole(agenceId, role));
    }

    @GetMapping("/nom")
    public ResponseEntity<List<EmployeDTO>> findByNom(@RequestParam String nom) {
        return ResponseEntity.ok(employeService.findByNomContaining(nom));
    }
}
