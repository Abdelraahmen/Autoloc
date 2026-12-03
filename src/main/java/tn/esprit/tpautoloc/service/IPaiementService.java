package tn.esprit.tpautoloc.service;

import java.time.LocalDate;
import tn.esprit.tpautoloc.web.dto.PaiementDTO;

import java.util.List;

public interface IPaiementService {
    PaiementDTO findById(Long id);
    List<PaiementDTO> findAll();

    // ---- Atelier 8 ----
    List<PaiementDTO> findByContrat(Long contratId);
    List<PaiementDTO> findByDatePaiementBetween(LocalDate debut, LocalDate fin);
}
