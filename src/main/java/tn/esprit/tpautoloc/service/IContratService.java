package tn.esprit.tpautoloc.service;

import java.time.LocalDate;
import tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.tpautoloc.web.dto.ContratDTO;

import java.util.List;

public interface IContratService {
    ContratDTO create(ContratDTO dto);
    ContratDTO findById(Long id);
    List<ContratDTO> findAll();
    ContratDTO update(Long id, ContratDTO dto);
    void deleteById(Long id);

    // ---- Atelier 8 ----
    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();
    List<ContratDTO> trouverContratsAEcheanceProche(LocalDate aujourdhui, LocalDate dateLimite);
}
