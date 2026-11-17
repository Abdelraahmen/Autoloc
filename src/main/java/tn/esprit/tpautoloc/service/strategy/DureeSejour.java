package tn.esprit.tpautoloc.service.strategy;

import java.time.temporal.ChronoUnit;
import tn.esprit.tpautoloc.domain.Reservation;

/**
 * Calcul de la durée d'une réservation, partagé par les stratégies et la factory
 * (évite de recopier la même règle à quatre endroits).
 * Exemple : du 2024-01-01 au 2024-01-08 = 7 jours.
 */
public final class DureeSejour {

    private DureeSejour() {
    }

    public static long enJours(Reservation reservation) {
        if (reservation == null || reservation.getDateDebut() == null || reservation.getDateFin() == null) {
            throw new IllegalArgumentException(
                    "La réservation doit avoir une date de début et une date de fin");
        }
        return ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin());
    }

    /** Facturation d'au moins 1 jour, même pour une location du début à la fin le même jour. */
    public static long joursFacturables(Reservation reservation) {
        return Math.max(1, enJours(reservation));
    }
}
