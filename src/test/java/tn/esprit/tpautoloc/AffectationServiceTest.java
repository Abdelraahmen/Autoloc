package tn.esprit.tpautoloc;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.tpautoloc.domain.Agence;
import tn.esprit.tpautoloc.domain.Employe;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.repository.IAgenceRepository;
import tn.esprit.tpautoloc.repository.IEmployeRepository;
import tn.esprit.tpautoloc.repository.IVehiculeRepository;
import tn.esprit.tpautoloc.service.impl.EmployeServiceImpl;
import tn.esprit.tpautoloc.service.impl.VehiculeServiceImpl;
import tn.esprit.tpautoloc.web.mapper.EmployeMapper;
import tn.esprit.tpautoloc.web.mapper.VehiculeMapper;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AffectationServiceTest {
    @Mock IVehiculeRepository vehiculeRepository;
    @Mock IEmployeRepository employeRepository;
    @Mock IAgenceRepository agenceRepository;
    @Mock VehiculeMapper vehiculeMapper;
    @Mock EmployeMapper employeMapper;
    @InjectMocks VehiculeServiceImpl vehiculeService;
    @InjectMocks EmployeServiceImpl employeService;

    @Test void affecterVehiculeAAgenceMetAJourLeCoteProprietaire() {
        Vehicule v = new Vehicule(); Agence a = new Agence();
        when(vehiculeRepository.findById(10L)).thenReturn(Optional.of(v));
        when(agenceRepository.findById(20L)).thenReturn(Optional.of(a));
        vehiculeService.affecterVehiculeAAgence(10L, 20L);
        assertSame(a, v.getAgence()); verify(vehiculeRepository).save(v);
    }
    @Test void affecterVehiculeAvecAgenceInexistanteEchoue() {
        when(vehiculeRepository.findById(10L)).thenReturn(Optional.of(new Vehicule()));
        when(agenceRepository.findById(20L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> vehiculeService.affecterVehiculeAAgence(10L, 20L));
        verify(vehiculeRepository, never()).save(any());
    }
    @Test void desaffecterVehiculeRetireAgence() {
        Vehicule v = new Vehicule(); v.setAgence(new Agence());
        when(vehiculeRepository.findById(10L)).thenReturn(Optional.of(v));
        vehiculeService.desaffecterVehiculeDeAgence(10L);
        assertNull(v.getAgence()); verify(vehiculeRepository).save(v);
    }
    @Test void affecterEmployeAAgenceMetAJourLeCoteProprietaire() {
        Employe e = new Employe(); Agence a = new Agence();
        when(employeRepository.findById(11L)).thenReturn(Optional.of(e));
        when(agenceRepository.findById(21L)).thenReturn(Optional.of(a));
        employeService.affecterEmployeAAgence(11L, 21L);
        assertSame(a, e.getAgence()); verify(employeRepository).save(e);
    }
    @Test void affecterEmployeAvecEmployeInexistantEchoue() {
        when(employeRepository.findById(11L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> employeService.affecterEmployeAAgence(11L, 21L));
        verify(employeRepository, never()).save(any());
    }
    @Test void desaffecterEmployeRetireAgence() {
        Employe e = new Employe(); e.setAgence(new Agence());
        when(employeRepository.findById(11L)).thenReturn(Optional.of(e));
        employeService.desaffecterEmployeDeAgence(11L);
        assertNull(e.getAgence()); verify(employeRepository).save(e);
    }
}
