package tn.esprit.tpautoloc.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.domain.enums.CategorieVehicule;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    // ===== Atelier 8 - Partie I : Query Methods =====
    // NB : les identifiants du modèle s'appellent idAgence / idVehicule (pas "id"),
    // donc findByAgence_Id... devient findByAgence_IdAgence...

    List<Vehicule> findByAgenceVille(String ville);

    List<Vehicule> findByStatutAndAgence_IdAgence(StatutVehicule statut, Long agenceId);

    Page<Vehicule> findByStatut(StatutVehicule statut, Pageable pageable);

    List<Vehicule> findByAgence_VilleAndCategorie(String ville, CategorieVehicule categorie);

    boolean existsByIdVehiculeAndStatut(Long vehiculeId, StatutVehicule statut);

    long countByStatut(StatutVehicule statut);

    List<Vehicule> findByTarifJournalierLessThan(BigDecimal tarif);

    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal tarif);

    List<Vehicule> findAllByOrderByTarifJournalierAsc();

    // ===== Atelier 8 - Partie II : JPQL =====

    /**
     * Véhicules DISPONIBLES d'une ville + catégorie, sans réservation active
     * (EN_ATTENTE / CONFIRMEE) qui chevauche [dateDebut, dateFin].
     * Chevauchement strict : une réservation qui se termine le jour où la
     * nouvelle commence (ou inversement) ne bloque pas.
     */
    @Query("""
            select v from Vehicule v
            where v.agence.ville = :ville
              and v.categorie = :categorie
              and v.statut = tn.esprit.tpautoloc.domain.enums.StatutVehicule.DISPONIBLE
              and not exists (
                    select r.idReservation from Reservation r
                    where r.vehicule = v
                      and r.statut in (tn.esprit.tpautoloc.domain.enums.StatutReservation.EN_ATTENTE,
                                       tn.esprit.tpautoloc.domain.enums.StatutReservation.CONFIRMEE)
                      and r.dateDebut < :dateFin
                      and r.dateFin > :dateDebut)
            order by v.tarifJournalier asc
            """)
    List<Vehicule> rechercherVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);

    /**
     * Véhicules encore marqués LOUE dont une réservation CONFIRMEE
     * est arrivée à terme (dateFin <= aujourd'hui) : à libérer.
     */
    @Query("""
            select distinct v from Vehicule v join v.reservations r
            where v.statut = tn.esprit.tpautoloc.domain.enums.StatutVehicule.LOUE
              and r.statut = tn.esprit.tpautoloc.domain.enums.StatutReservation.CONFIRMEE
              and r.dateFin <= :aujourdhui
            """)
    List<Vehicule> trouverVehiculesAReleaser(@Param("aujourdhui") LocalDate aujourdhui);
}
