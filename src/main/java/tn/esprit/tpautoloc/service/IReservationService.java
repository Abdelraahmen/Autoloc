package tn.esprit.tpautoloc.service;

import java.time.LocalDate;
import org.springframework.data.domain.Pageable;
import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.web.dto.TopClientDTO;
import tn.esprit.tpautoloc.web.dto.ReservationRequestDTO;
import tn.esprit.tpautoloc.web.dto.ReservationResponseDTO;
import tn.esprit.tpautoloc.web.dto.ReservationUpdateDTO;

import java.util.List;

public interface IReservationService {
    ReservationResponseDTO create(ReservationRequestDTO dto);
    ReservationResponseDTO update(Long id, ReservationUpdateDTO dto);
    ReservationResponseDTO findById(Long id);
    List<ReservationResponseDTO> findAll();
    void deleteById(Long id);

    // ---- Atelier 8 ----
    List<ReservationResponseDTO> findByClient(Long clientId);
    List<ReservationResponseDTO> findByStatut(StatutReservation statut);
    List<ReservationResponseDTO> findByDateDebutBetween(LocalDate debut, LocalDate fin);
    List<TopClientDTO> topClients(Pageable pageable);
}
