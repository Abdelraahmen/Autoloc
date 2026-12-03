package tn.esprit.tpautoloc.service.impl;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.repository.IPaiementRepository;
import tn.esprit.tpautoloc.service.IPaiementService;
import tn.esprit.tpautoloc.web.dto.PaiementDTO;
import tn.esprit.tpautoloc.web.mapper.PaiementMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaiementServiceImpl implements IPaiementService {

    private final IPaiementRepository paiementRepository;
    private final PaiementMapper paiementMapper;

    @Override
    public PaiementDTO findById(Long id) {
        return paiementMapper.toDto(
                paiementRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Paiement", id)));
    }

    @Override
    public List<PaiementDTO> findAll() {
        return paiementRepository.findAll().stream()
                .map(paiementMapper::toDto)
                .toList();
    }

    // ---- Atelier 8 ----

    @Override
    public List<PaiementDTO> findByContrat(Long contratId) {
        return paiementRepository.findByContrat_IdContrat(contratId).stream().map(paiementMapper::toDto).toList();
    }

    @Override
    public List<PaiementDTO> findByDatePaiementBetween(LocalDate debut, LocalDate fin) {
        return paiementRepository.findByDatePaiementBetween(debut, fin).stream().map(paiementMapper::toDto).toList();
    }
}
