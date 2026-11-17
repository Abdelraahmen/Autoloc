package tn.esprit.tpautoloc;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import tn.esprit.tpautoloc.domain.Reservation;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.service.strategy.TarifLongueDureeStrategy;
import tn.esprit.tpautoloc.service.strategy.TarifStandardStrategy;
import tn.esprit.tpautoloc.service.strategy.TarifWeekendStrategy;

/**
 * Atelier 6 - Strategy : chaque stratégie calcule le prix à partir du tarif journalier du véhicule.
 * Véhicule à 100 DT/jour, réservation de 5 jours (500 DT avant remise).
 */
class TarificationStrategyTest {

    private final Vehicule vehicule = vehiculeA100();
    private final Reservation reservation = reservationDe5Jours();

    private static Vehicule vehiculeA100() {
        Vehicule v = new Vehicule();
        v.setTarifJournalier(new BigDecimal("100.00"));
        return v;
    }

    private static Reservation reservationDe5Jours() {
        Reservation r = new Reservation();
        r.setDateDebut(LocalDate.of(2024, 3, 4));
        r.setDateFin(LocalDate.of(2024, 3, 9));
        return r;
    }

    @Test
    void standardNeFaitAucuneRemise() {
        assertThat(new TarifStandardStrategy().calculerTarif(vehicule, reservation))
                .isEqualByComparingTo("500.00");
    }

    @Test
    void weekendApplique10PourCentDeRemise() {
        assertThat(new TarifWeekendStrategy().calculerTarif(vehicule, reservation))
                .isEqualByComparingTo("450.00");
    }

    @Test
    void longueDureeApplique20PourCentDeRemise() {
        assertThat(new TarifLongueDureeStrategy().calculerTarif(vehicule, reservation))
                .isEqualByComparingTo("400.00");
    }
}
