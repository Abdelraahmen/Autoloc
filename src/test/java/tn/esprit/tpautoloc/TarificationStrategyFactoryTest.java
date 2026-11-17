package tn.esprit.tpautoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.tpautoloc.domain.Reservation;
import tn.esprit.tpautoloc.service.factory.TarificationStrategyFactory;
import tn.esprit.tpautoloc.service.strategy.ITarificationStrategy;
import tn.esprit.tpautoloc.service.strategy.TarifLongueDureeStrategy;
import tn.esprit.tpautoloc.service.strategy.TarifStandardStrategy;
import tn.esprit.tpautoloc.service.strategy.TarifWeekendStrategy;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Atelier 6 — Factory Test
 *
 * Résumé des cas couverts :
 *  Test 1 : 7 j  — mercredi  → jours >= 7           → LONGUE_DUREE
 *  Test 2 : 7 j  — mercredi  → jours >= 7 (limite)  → LONGUE_DUREE
 *  Test 3 : 2 j  — vendredi  → jours <= 3 && weekend → WEEKEND
 *  Test 4 : 4 j  — lundi     → fallback              → STANDARD
 */
class TarificationStrategyFactoryTest {

    // -----------------------------------------------------------------------
    // Champs
    // -----------------------------------------------------------------------
    private TarificationStrategyFactory factory;
    private TarifStandardStrategy standard;
    private TarifWeekendStrategy weekend;
    private TarifLongueDureeStrategy longueDuree;

    // -----------------------------------------------------------------------
    // Initialisation avant chaque test
    // -----------------------------------------------------------------------
    @BeforeEach
    void setUp() {
        standard   = new TarifStandardStrategy();
        weekend    = new TarifWeekendStrategy();
        longueDuree = new TarifLongueDureeStrategy();

        factory = new TarificationStrategyFactory(List.of(standard, weekend, longueDuree));
    }

    // -----------------------------------------------------------------------
    // Helper : construit une Reservation minimale avec seulement les dates
    // -----------------------------------------------------------------------
    private Reservation buildReservation(LocalDate debut, LocalDate fin) {
        Reservation r = new Reservation();
        r.setDateDebut(debut);
        r.setDateFin(fin);
        return r;
    }

    // -----------------------------------------------------------------------
    // Test 1 : longue durée (≥ 7 jours)
    // dateDebut = 2024-01-01 (lundi), dateFin = 2024-01-08 → 7 jours
    // -----------------------------------------------------------------------
    @Test
    void doitRetournerLongueDureePour7JoursOuPlus() {
        Reservation reservation = buildReservation(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 8));

        ITarificationStrategy resultat = factory.resoudre(reservation);

        assertThat(resultat).isInstanceOf(TarifLongueDureeStrategy.class);
        assertThat(resultat.getCode()).isEqualTo("LONGUE_DUREE");
    }

    // -----------------------------------------------------------------------
    // Test 2 : borne exacte à 7 jours
    // dateDebut = 2024-05-01, dateFin = 2024-05-08 → exactement 7 jours
    // -----------------------------------------------------------------------
    @Test
    void doitRetournerLongueDureePourExactement7Jours() {
        Reservation reservation = buildReservation(
                LocalDate.of(2024, 5, 1),
                LocalDate.of(2024, 5, 8));

        ITarificationStrategy resultat = factory.resoudre(reservation);

        assertThat(resultat.getCode()).isEqualTo("LONGUE_DUREE");
    }

    // -----------------------------------------------------------------------
    // Test 3 : court séjour commençant un vendredi
    // dateDebut = 2024-03-08 (vendredi), dateFin = 2024-03-10 → 2 jours
    // -----------------------------------------------------------------------
    @Test
    void doitRetournerWeekendPourCourtSejourVendredi() {
        // Vérification : 2024-03-08 est bien un vendredi
        assertThat(LocalDate.of(2024, 3, 8).getDayOfWeek().name()).isEqualTo("FRIDAY");

        Reservation reservation = buildReservation(
                LocalDate.of(2024, 3, 8),
                LocalDate.of(2024, 3, 10));

        ITarificationStrategy resultat = factory.resoudre(reservation);

        assertThat(resultat).isInstanceOf(TarifWeekendStrategy.class);
        assertThat(resultat.getCode()).isEqualTo("WEEKEND");
    }

    // -----------------------------------------------------------------------
    // Test 4 : durée moyenne (4 à 6 jours) — fallback standard
    // dateDebut = 2024-03-04 (lundi), dateFin = 2024-03-08 → 4 jours
    // -----------------------------------------------------------------------
    @Test
    void doitRetournerStandardPourMoyenneDuree() {
        Reservation reservation = buildReservation(
                LocalDate.of(2024, 3, 4),
                LocalDate.of(2024, 3, 8));

        ITarificationStrategy resultat = factory.resoudre(reservation);

        assertThat(resultat.getCode()).isEqualTo("STANDARD");
    }
}
