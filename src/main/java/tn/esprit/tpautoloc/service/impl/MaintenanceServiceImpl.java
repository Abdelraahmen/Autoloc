package tn.esprit.tpautoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.Maintenance;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.repository.IMaintenanceRepository;
import tn.esprit.tpautoloc.repository.IVehiculeRepository;
import tn.esprit.tpautoloc.service.IMaintenanceService;
import tn.esprit.tpautoloc.web.dto.MaintenanceDTO;
import tn.esprit.tpautoloc.web.mapper.MaintenanceMapper;
import java.util.List;

@Service @RequiredArgsConstructor @Transactional
public class MaintenanceServiceImpl implements IMaintenanceService {
    private final IMaintenanceRepository maintenanceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final MaintenanceMapper maintenanceMapper;

    @Override public MaintenanceDTO create(MaintenanceDTO dto) {
        validateDates(dto.getDateDebut(), dto.getDateFin());
        Maintenance entity = maintenanceMapper.toEntity(dto);
        if (dto.getVehiculeId() != null) {
            Vehicule vehicle = vehiculeRepository.findById(dto.getVehiculeId()).orElseThrow(() -> new ResourceNotFoundException("Vehicule", dto.getVehiculeId()));
            entity.setVehicule(vehicle);
        }
        return maintenanceMapper.toDto(maintenanceRepository.save(entity));
    }
    @Override public Maintenance create(Maintenance entity) {
        validateDates(entity.getDateDebut(), entity.getDateFin());
        return maintenanceRepository.save(entity);
    }
    @Override @Transactional(readOnly = true) public MaintenanceDTO findById(Long id) {
        return maintenanceMapper.toDto(maintenanceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Maintenance", id)));
    }
    @Override @Transactional(readOnly = true) public List<MaintenanceDTO> findAll() {
        return maintenanceRepository.findAll().stream().map(maintenanceMapper::toDto).toList();
    }
    @Override public MaintenanceDTO update(Long id, MaintenanceDTO dto) {
        validateDates(dto.getDateDebut(), dto.getDateFin());
        Maintenance existing = maintenanceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
        existing.setDateDebut(dto.getDateDebut());
        existing.setDateFin(dto.getDateFin());
        existing.setDescription(dto.getDescription());
        if (dto.getVehiculeId() != null) {
            Vehicule vehicle = vehiculeRepository.findById(dto.getVehiculeId()).orElseThrow(() -> new ResourceNotFoundException("Vehicule", dto.getVehiculeId()));
            existing.setVehicule(vehicle);
        }
        return maintenanceMapper.toDto(maintenanceRepository.save(existing));
    }
    @Override public void deleteById(Long id) {
        if (!maintenanceRepository.existsById(id)) throw new ResourceNotFoundException("Maintenance", id);
        maintenanceRepository.deleteById(id);
    }
    private void validateDates(java.time.LocalDate start, java.time.LocalDate end) {
        if (start == null || end == null) throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires");
        if (end.isBefore(start)) throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
    }
}
