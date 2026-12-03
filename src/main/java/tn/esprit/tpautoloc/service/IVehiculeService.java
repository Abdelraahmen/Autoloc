package tn.esprit.tpautoloc.service;

import java.time.LocalDate;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.domain.enums.CategorieVehicule;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import tn.esprit.tpautoloc.web.dto.VehiculeDTO;

import java.util.List;

public interface IVehiculeService {
    VehiculeDTO create(VehiculeDTO dto);
    VehiculeDTO findById(Long id);
    List<VehiculeDTO> findAll();
    VehiculeDTO update(Long id, VehiculeDTO dto);
    void deleteById(Long id);
    void affecterVehiculeAAgence(Long vehiculeId, Long agenceId);
    void desaffecterVehiculeDeAgence(Long vehiculeId);

    // ---- Atelier 8 ----
    List<VehiculeDTO> findByAgenceVille(String ville);
    Page<VehiculeDTO> findByStatut(StatutVehicule statut, Pageable pageable);
    List<VehiculeDTO> findByVilleAndCategorie(String ville, CategorieVehicule categorie);
    List<VehiculeDTO> rechercherDisponibles(String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin);
    List<VehiculeDTO> trouverVehiculesAReleaser(LocalDate aujourdhui);
}
