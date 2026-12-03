package tn.esprit.tpautoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.*;
import tn.esprit.tpautoloc.domain.enums.*;
import tn.esprit.tpautoloc.repository.*;
import tn.esprit.tpautoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.tpautoloc.web.dto.TopClientDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Atelier 8 - tests des Query Methods et des requêtes JPQL.
 * @Transactional : chaque test est annulé (rollback), la base reste propre.
 * Les noms de ville sont uniques (préfixe "TestVille") pour ne pas être
 * perturbés par les données déjà présentes en base.
 */
@SpringBootTest
@Transactional
class Atelier8RepositoryTests {

    @Autowired IAgenceRepository agenceRepository;
    @Autowired IVehiculeRepository vehiculeRepository;
    @Autowired IclientRepository clientRepository;
    @Autowired IReservationRepository reservationRepository;
    @Autowired IContratRepository contratRepository;
    @Autowired IEmployeRepository employeRepository;
    @Autowired IPaiementRepository paiementRepository;

    static final String VILLE = "TestVilleA8";
    Agence agence;
    Vehicule v1, v2;
    Client c1, c2;

    @BeforeEach
    void init() {
        agence = new Agence();
        agence.setNom("AgenceA8");
        agence.setVille(VILLE);
        agence = agenceRepository.save(agence);

        v1 = vehicule("A8-001", CategorieVehicule.BERLINE, "100", StatutVehicule.DISPONIBLE);
        v2 = vehicule("A8-002", CategorieVehicule.BERLINE, "200", StatutVehicule.DISPONIBLE);

        c1 = client("Alpha", "alpha.a8@test.tn", "P-A8-1");
        c2 = client("Beta", "beta.a8@test.tn", "P-A8-2");
    }

    // ---------- Partie I ----------

    @Test
    void queryMethodsVehicule() {
        assertEquals(2, vehiculeRepository.findByAgenceVille(VILLE).size());
        assertTrue(vehiculeRepository.findByAgenceVille("VilleInexistante").isEmpty());
        assertEquals(2, vehiculeRepository.findByAgence_VilleAndCategorie(VILLE, CategorieVehicule.BERLINE).size());
        assertTrue(vehiculeRepository.existsByIdVehiculeAndStatut(v1.getIdVehicule(), StatutVehicule.DISPONIBLE));
        assertFalse(vehiculeRepository.existsByIdVehiculeAndStatut(v1.getIdVehicule(), StatutVehicule.LOUE));
        assertEquals(1, vehiculeRepository.findByStatutAndAgence_IdAgence(StatutVehicule.DISPONIBLE, agence.getIdAgence()).stream()
                .filter(v -> v.getTarifJournalier().compareTo(new BigDecimal("150")) < 0).count());
        assertTrue(vehiculeRepository.findByTarifJournalierLessThan(new BigDecimal("150")).contains(v1));
        assertTrue(vehiculeRepository.findByTarifJournalierGreaterThan(new BigDecimal("150")).contains(v2));
        var page = vehiculeRepository.findByStatut(StatutVehicule.DISPONIBLE, PageRequest.of(0, 1));
        assertEquals(1, page.getContent().size());
        List<Vehicule> tries = vehiculeRepository.findAllByOrderByTarifJournalierAsc();
        for (int i = 1; i < tries.size(); i++) {
            assertTrue(tries.get(i - 1).getTarifJournalier().compareTo(tries.get(i).getTarifJournalier()) <= 0);
        }
    }

    @Test
    void queryMethodsClient() {
        assertTrue(clientRepository.findByEmail("alpha.a8@test.tn").isPresent());
        assertTrue(clientRepository.findByEmail("nope@test.tn").isEmpty());
        assertTrue(clientRepository.existsByEmail("beta.a8@test.tn"));
        assertTrue(clientRepository.findByNumPermis("P-A8-2").isPresent());
        assertFalse(clientRepository.findByNomContaining("lph").isEmpty());
    }

    // ---------- Partie II : JPQL ----------

    @Test
    void disponibles_sansReservation() {
        List<Vehicule> r = vehiculeRepository.rechercherVehiculesDisponibles(VILLE, CategorieVehicule.BERLINE,
                LocalDate.of(2030, 1, 1), LocalDate.of(2030, 1, 5));
        assertEquals(2, r.size());
        assertEquals(v1, r.get(0)); // tri par tarif croissant
    }

    @Test
    void disponibles_chevauchementBornesEtNonChevauchement() {
        reservation(c1, v1, StatutReservation.CONFIRMEE, "2030-01-10", "2030-01-15");

        // chevauche -> v1 exclu
        assertFalse(dispo("2030-01-12", "2030-01-20").contains(v1));
        // touche aux bornes (début = fin existante) -> v1 disponible
        assertTrue(dispo("2030-01-15", "2030-01-20").contains(v1));
        // touche aux bornes (fin = début existant) -> v1 disponible
        assertTrue(dispo("2030-01-05", "2030-01-10").contains(v1));
        // ne chevauche pas -> disponible
        assertTrue(dispo("2030-02-01", "2030-02-05").contains(v1));
        // une réservation ANNULEE ne bloque pas
        reservation(c2, v2, StatutReservation.ANNULEE, "2030-03-01", "2030-03-10");
        assertTrue(dispo("2030-03-02", "2030-03-05").contains(v2));
    }

    @Test
    void disponibles_aucunResultat() {
        assertTrue(vehiculeRepository.rechercherVehiculesDisponibles("VilleInexistante", CategorieVehicule.SUV,
                LocalDate.of(2030, 1, 1), LocalDate.of(2030, 1, 5)).isEmpty());
    }

    @Test
    void vehiculesAReleaser() {
        v1.setStatut(StatutVehicule.LOUE);
        vehiculeRepository.save(v1);
        reservation(c1, v1, StatutReservation.CONFIRMEE, "2030-01-01", "2030-01-05");

        assertTrue(vehiculeRepository.trouverVehiculesAReleaser(LocalDate.of(2030, 1, 5)).contains(v1));
        assertFalse(vehiculeRepository.trouverVehiculesAReleaser(LocalDate.of(2030, 1, 4)).contains(v1));
    }

    @Test
    void topClients_ordreEtPagination() {
        reservation(c1, v1, StatutReservation.CONFIRMEE, "2030-01-01", "2030-01-02");
        reservation(c1, v2, StatutReservation.CONFIRMEE, "2030-02-01", "2030-02-02");
        reservation(c2, v1, StatutReservation.CONFIRMEE, "2030-03-01", "2030-03-02");

        List<TopClientDTO> top = reservationRepository.topClients(PageRequest.of(0, 1000));
        int i1 = indexOf(top, c1.getIdClient()), i2 = indexOf(top, c2.getIdClient());
        assertTrue(i1 >= 0 && i2 >= 0 && i1 < i2);
        assertEquals(2L, top.get(i1).nombreReservations());
        assertEquals(1L, top.get(i2).nombreReservations());
        assertEquals(1, reservationRepository.topClients(PageRequest.of(0, 1)).size());
    }

    @Test
    void chiffreAffaires_contratsValidesNonAnnules() {
        contrat(reservation(c1, v1, StatutReservation.CONFIRMEE, "2030-01-01", "2030-01-02"), "300", true);
        contrat(reservation(c1, v2, StatutReservation.CONFIRMEE, "2030-02-01", "2030-02-02"), "200", true);
        contrat(reservation(c2, v1, StatutReservation.CONFIRMEE, "2030-03-01", "2030-03-02"), "999", false); // invalide
        contrat(reservation(c2, v2, StatutReservation.ANNULEE, "2030-04-01", "2030-04-02"), "888", true);    // annulée

        ChiffreAffaireAgenceDTO dto = contratRepository.chiffreAffaireParAgence().stream()
                .filter(d -> d.agenceId().equals(agence.getIdAgence())).findFirst().orElseThrow();
        assertEquals(0, new BigDecimal("500").compareTo(dto.chiffreAffaires()));
        assertEquals("AgenceA8", dto.nomAgence());
    }

    @Test
    void contratsAEcheance() {
        Contrat c = contrat(reservation(c1, v1, StatutReservation.CONFIRMEE, "2030-01-01", "2030-01-10"), "100", true);
        assertTrue(contratRepository.trouverContratsAEcheanceProche(LocalDate.of(2030, 1, 8), LocalDate.of(2030, 1, 12)).contains(c));
        assertFalse(contratRepository.trouverContratsAEcheanceProche(LocalDate.of(2030, 1, 11), LocalDate.of(2030, 1, 20)).contains(c));
    }

    // ---------- Partie I (complément) ----------

    @Test
    void countByStatutVehicule() {
        long avant = vehiculeRepository.countByStatut(StatutVehicule.DISPONIBLE);
        assertTrue(avant >= 2);
        v1.setStatut(StatutVehicule.LOUE);
        vehiculeRepository.saveAndFlush(v1);
        assertEquals(avant - 1, vehiculeRepository.countByStatut(StatutVehicule.DISPONIBLE));
    }

    @Test
    void queryMethodsReservation() {
        Reservation r1 = reservation(c1, v1, StatutReservation.CONFIRMEE, "2030-01-10", "2030-01-15");
        Reservation r2 = reservation(c2, v2, StatutReservation.ANNULEE, "2030-02-10", "2030-02-15");

        assertTrue(reservationRepository.findByClientIdClient(c1.getIdClient()).contains(r1));
        assertTrue(reservationRepository.findByClientIdClient(-1L).isEmpty());

        // statut différent de ANNULEE pour v1 -> r1 ; pour v2 -> rien
        assertTrue(reservationRepository.findByVehicule_IdVehiculeAndStatutNot(v1.getIdVehicule(), StatutReservation.ANNULEE).contains(r1));
        assertTrue(reservationRepository.findByVehicule_IdVehiculeAndStatutNot(v2.getIdVehicule(), StatutReservation.ANNULEE).isEmpty());

        assertTrue(reservationRepository.findByStatut(StatutReservation.ANNULEE).contains(r2));
        assertFalse(reservationRepository.findByStatut(StatutReservation.ANNULEE).contains(r1));

        // Between est inclusif aux bornes
        List<Reservation> periode = reservationRepository.findByDateDebutBetween(LocalDate.parse("2030-01-10"), LocalDate.parse("2030-01-31"));
        assertTrue(periode.contains(r1));
        assertFalse(periode.contains(r2));
        assertTrue(reservationRepository.findByDateDebutBetween(LocalDate.parse("2031-01-01"), LocalDate.parse("2031-01-31")).isEmpty());

        // After est strict
        assertTrue(reservationRepository.findByDateFinAfter(LocalDate.parse("2030-01-14")).contains(r1));
        assertFalse(reservationRepository.findByDateFinAfter(LocalDate.parse("2030-01-15")).contains(r1));

        assertTrue(reservationRepository.findByStatutAndVehiculeAgenceIdAgence(StatutReservation.CONFIRMEE, agence.getIdAgence()).contains(r1));
        assertTrue(reservationRepository.findByStatutAndVehiculeAgenceIdAgence(StatutReservation.TERMINEE, agence.getIdAgence()).isEmpty());

        assertTrue(reservationRepository.existsByVehicule_IdVehiculeAndStatut(v1.getIdVehicule(), StatutReservation.CONFIRMEE));
        assertFalse(reservationRepository.existsByVehicule_IdVehiculeAndStatut(v1.getIdVehicule(), StatutReservation.ANNULEE));
    }

    @Test
    void queryMethodsEmploye() {
        Employe e1 = employe("Salah", RoleEmploye.MANAGER);
        Employe e2 = employe("Samir", RoleEmploye.AGENT);

        List<Employe> parAgence = employeRepository.findByAgenceNom("AgenceA8");
        assertTrue(parAgence.contains(e1) && parAgence.contains(e2));
        assertTrue(employeRepository.findByAgenceNom("AgenceInexistante").isEmpty());

        List<Employe> managers = employeRepository.findByAgence_IdAgenceAndRole(agence.getIdAgence(), RoleEmploye.MANAGER);
        assertEquals(List.of(e1), managers);
        assertEquals(List.of(e2), employeRepository.findByAgence_IdAgenceAndRole(agence.getIdAgence(), RoleEmploye.AGENT));

        assertTrue(employeRepository.findByNomContaining("alah").contains(e1));
        assertTrue(employeRepository.findByNomContaining("zzzz").isEmpty());
    }

    @Test
    void queryMethodsAgence() {
        assertEquals(agence.getIdAgence(), agenceRepository.findByVille(VILLE).orElseThrow().getIdAgence());
        assertTrue(agenceRepository.findByVille("VilleInexistante").isEmpty());
        assertTrue(agenceRepository.findAllByNomContaining("genceA8").stream()
                .anyMatch(a -> a.getIdAgence().equals(agence.getIdAgence())));
        assertTrue(agenceRepository.findAllByNomContaining("zzzz").isEmpty());
    }

    @Test
    void queryMethodsPaiement() {
        Contrat ct = contrat(reservation(c1, v1, StatutReservation.CONFIRMEE, "2030-01-01", "2030-01-02"), "300", true);
        Paiement p = paiement(ct, "100", "2030-01-05");
        paiement(ct, "200", "2030-03-05");

        assertEquals(2, paiementRepository.findByContrat_IdContrat(ct.getIdContrat()).size());
        assertTrue(paiementRepository.findByContrat_IdContrat(-1L).isEmpty());

        List<Paiement> periode = paiementRepository.findByDatePaiementBetween(LocalDate.parse("2030-01-05"), LocalDate.parse("2030-02-01"));
        assertEquals(List.of(p), periode); // borne inclusive, 2e paiement hors période
        assertTrue(paiementRepository.findByDatePaiementBetween(LocalDate.parse("2035-01-01"), LocalDate.parse("2035-02-01")).isEmpty());
    }

    // ---------- helpers ----------

    private List<Vehicule> dispo(String d, String f) {
        return vehiculeRepository.rechercherVehiculesDisponibles(VILLE, CategorieVehicule.BERLINE,
                LocalDate.parse(d), LocalDate.parse(f));
    }

    private int indexOf(List<TopClientDTO> l, Long id) {
        for (int i = 0; i < l.size(); i++) if (l.get(i).clientId().equals(id)) return i;
        return -1;
    }

    private Vehicule vehicule(String immat, CategorieVehicule cat, String tarif, StatutVehicule st) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immat); v.setMarque("M"); v.setModele("X");
        v.setCategorie(cat); v.setTarifJournalier(new BigDecimal(tarif)); v.setStatut(st);
        v.setAgence(agence);
        return vehiculeRepository.save(v);
    }

    private Client client(String nom, String email, String permis) {
        Client c = new Client();
        c.setNom(nom); c.setPrenom("Test"); c.setEmail(email); c.setNumPermis(permis);
        return clientRepository.save(c);
    }

    private Reservation reservation(Client c, Vehicule v, StatutReservation st, String d, String f) {
        Reservation r = new Reservation();
        r.setClient(c); r.setVehicule(v); r.setStatut(st);
        r.setDateDebut(LocalDate.parse(d)); r.setDateFin(LocalDate.parse(f));
        return reservationRepository.save(r);
    }

    private Contrat contrat(Reservation r, String montant, boolean valide) {
        Contrat c = new Contrat();
        c.setReservation(r); c.setMontantTotal(new BigDecimal(montant));
        c.setValide(valide); c.setDateSignature(LocalDate.now());
        return contratRepository.save(c);
    }

    private Employe employe(String nom, RoleEmploye role) {
        Employe e = new Employe();
        e.setNom(nom); e.setPrenom("Test"); e.setRole(role); e.setAgence(agence);
        return employeRepository.save(e);
    }

    private Paiement paiement(Contrat ct, String montant, String date) {
        Paiement p = new Paiement();
        p.setContrat(ct); p.setMontant(new BigDecimal(montant));
        p.setDatePaiement(LocalDate.parse(date)); p.setModePaiement(ModePaiement.CARTE);
        return paiementRepository.save(p);
    }
}
