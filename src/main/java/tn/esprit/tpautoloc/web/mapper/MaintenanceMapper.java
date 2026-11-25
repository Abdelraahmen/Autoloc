package tn.esprit.tpautoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.tpautoloc.domain.Maintenance;
import tn.esprit.tpautoloc.web.dto.MaintenanceDTO;

@Component
public class MaintenanceMapper {
    public MaintenanceDTO toDto(Maintenance entity) {
        return MaintenanceDTO.builder()
                .id(entity.getIdMaintenance())
                .dateDebut(entity.getDateDebut())
                .dateFin(entity.getDateFin())
                .description(entity.getDescription())
                .vehiculeId(entity.getVehicule() == null ? null : entity.getVehicule().getIdVehicule())
                .build();
    }
    public Maintenance toEntity(MaintenanceDTO dto) {
        Maintenance entity = new Maintenance();
        entity.setIdMaintenance(dto.getId());
        entity.setDateDebut(dto.getDateDebut());
        entity.setDateFin(dto.getDateFin());
        entity.setDescription(dto.getDescription());
        return entity;
    }
}
