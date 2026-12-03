package tn.esprit.tpautoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpautoloc.domain.Contrat;
import tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    /**
     * Règle de calcul : somme de montantTotal des contrats valides (valide = true)
     * dont la réservation n'est pas ANNULEE, regroupée par agence du véhicule.
     * Les agences sans contrat éligible n'apparaissent pas.
     */
    @Query("""
            select new tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO(a.idAgence, a.nom, sum(c.montantTotal))
            from Contrat c
              join c.reservation r
              join r.vehicule v
              join v.agence a
            where c.valide = true
              and r.statut <> tn.esprit.tpautoloc.domain.enums.StatutReservation.ANNULEE
            group by a.idAgence, a.nom
            order by sum(c.montantTotal) desc
            """)
    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();

    /**
     * Le modèle n'a pas de date d'échéance sur Contrat : on utilise la date de fin
     * de la réservation liée (fin de location) comme échéance.
     */
    @Query("""
            select c from Contrat c join c.reservation r
            where c.valide = true
              and r.dateFin between :aujourdhui and :dateLimite
            order by r.dateFin asc
            """)
    List<Contrat> trouverContratsAEcheanceProche(
            @Param("aujourdhui") LocalDate aujourdhui,
            @Param("dateLimite") LocalDate dateLimite);
}
