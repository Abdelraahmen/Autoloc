package tn.esprit.tpautoloc.legacy;

/**
 * AutoLoc v0 : première version "rapide" de l'application.
 * Classe volontairement MAL CONÇUE, conservée uniquement pour l'analyse de la Partie 1
 * (voir docs/patterns-notes.md). Elle n'est utilisée nulle part : ne pas l'imiter.
 *
 * Deux corrections minimales par rapport à l'énoncé pour qu'elle compile :
 *  - le paramètre s'appelle typeReservation (l'énoncé l'appelait typeVehicule mais utilisait typeReservation) ;
 *  - la méthode enregistrerPaiement() appelée dans louerVehicule() est déclarée.
 */
public class AutoLocManager {

    public void louerVehicule(String typeReservation, int nombreJours, String clientEmail) {
        double prix = 0;

        if (typeReservation.equals("LongDuree")) {
            prix = nombreJours * 120;
        } else if (typeReservation.equals("Weekend")) {
            prix = nombreJours * 180;
        } else if (typeReservation.equals("Standard")) {
            prix = nombreJours * 150;
        }

        System.out.println("Contrat créé");
        System.out.println("Prix total : " + prix);
        envoyerEmail(clientEmail);
        enregistrerPaiement();
        sauvegarderContrat();
    }

    private void envoyerEmail(String email) {
        System.out.println("Email envoyé à " + email);
    }

    private void envoyerSMS(String sms) {
        System.out.println("SMS envoyé à " + sms);
    }

    private void enregistrerPaiement() {
        System.out.println("Paiement enregistré");
    }

    private void sauvegarderContrat() {
        System.out.println("Contrat sauvegardé");
    }
}
