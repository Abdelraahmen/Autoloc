package tn.esprit.tpautoloc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import tn.esprit.tpautoloc.domain.Reservation;
import tn.esprit.tpautoloc.observer.IReservationObserver;
import tn.esprit.tpautoloc.observer.ReservationSubject;

/**
 * Atelier 6 - Observer (test unitaire pur) : le sujet prévient TOUS ses observateurs,
 * sans connaître leurs classes concrètes.
 */
class ReservationSubjectTest {

    /** Observateur de test : mémorise ce qu'il reçoit. */
    private static class EspionObserver implements IReservationObserver {
        final List<String> evenements = new ArrayList<>();

        @Override
        public void onReservationConfirmee(Reservation reservation) {
            evenements.add("CONFIRMEE");
        }

        @Override
        public void onReservationAnnulee(Reservation reservation) {
            evenements.add("ANNULEE");
        }
    }

    @Test
    void tousLesObservateursSontNotifies() {
        EspionObserver o1 = new EspionObserver();
        EspionObserver o2 = new EspionObserver();
        ReservationSubject subject = new ReservationSubject(List.of(o1, o2));
        Reservation reservation = new Reservation();

        subject.notifierConfirmation(reservation);
        subject.notifierAnnulation(reservation);

        assertEquals(List.of("CONFIRMEE", "ANNULEE"), o1.evenements);
        assertEquals(List.of("CONFIRMEE", "ANNULEE"), o2.evenements);
    }
}
