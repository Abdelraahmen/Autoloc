package tn.esprit.tpautoloc.service;

import tn.esprit.tpautoloc.domain.enums.RoleEmploye;
import tn.esprit.tpautoloc.web.dto.EmployeDTO;

import java.util.List;

public interface IEmployeService {
    EmployeDTO create(EmployeDTO dto);
    EmployeDTO findById(Long id);
    List<EmployeDTO> findAll();
    EmployeDTO update(Long id, EmployeDTO dto);
    void deleteById(Long id);
    void affecterEmployeAAgence(Long employeId, Long agenceId);
    void desaffecterEmployeDeAgence(Long employeId);

    // ---- Atelier 8 ----
    List<EmployeDTO> findByAgenceNom(String nomAgence);
    List<EmployeDTO> findByAgenceAndRole(Long agenceId, RoleEmploye role);
    List<EmployeDTO> findByNomContaining(String nom);
}
