package tn.esprit.tpautoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.tpautoloc.domain.Equipement;
import tn.esprit.tpautoloc.web.dto.EquipementDTO;

@Component
public class EquipementMapper {
    public EquipementDTO toDto(Equipement entity) {
        return EquipementDTO.builder().id(entity.getIdEquipement()).libelle(entity.getLibelle()).build();
    }
    public Equipement toEntity(EquipementDTO dto) {
        Equipement entity = new Equipement();
        entity.setIdEquipement(dto.getId());
        entity.setLibelle(dto.getLibelle());
        return entity;
    }
}
