package robots.sante;

import exceptions.AuthenticationException;
import exceptions.RobotException;

/**
 * Robot de désinfection autonome pour environnement hospitalier.
 *
 * Ce robot utilise :
 *  - De l'UV-C pour les zones non occupées (puissant, sans résidu)
 *  - Du peroxyde d'hydrogène vaporisé (HPV) pour les salles d'opération
 *  - Du désinfectant classique pour la routine
 *
 * GESTION DE CRITICITÉ :
 *  - ROUTINE        : chambre vide, couloir -> consomme 10% d'énergie
 *  - PRIORITAIRE    : salle d'opération avant intervention -> 20%
 *  - URGENCE_VITALE : zone de contamination active -> 35%, priorité absolue
 *
 * SÉCURITÉ :
 *  - L'accès aux zones sensibles (pharmacie, bloc opératoire) nécessite une authentification préalable.
 */
public class RobotDesinfection extends RobotSante {

    // Attributs spécifiques

    private String zoneCible;
    private String produitUtilise;
    private NiveauCriticite niveauCriticite;
    private boolean enDesinfection;
    private int zonesDesinfectees;

    // Constantes

    /** Zones nécessitant une authentification préalable */
    private static final String[] ZONES_SECURISEES = {
        "pharmacie", "bloc opératoire", "laboratoire", "réanimation"
    };

    // Constructeur

    public RobotDesinfection(String id, int x, int y, String codeAcces) {
        super(id, x, y, codeAcces);
        this.zoneCible       = null;
        this.produitUtilise  = "Désinfectant standard";
        this.niveauCriticite = NiveauCriticite.ROUTINE;
        this.enDesinfection  = false;
        this.zonesDesinfectees = 0;
    }

    // Méthode principale de désinfection

    /**
     * Lance la désinfection d'une zone avec un niveau de criticité donné.
     *
     *  - Si la zone est sécurisée -> authentification requise
     *  - Selon le niveau de criticité -> produit et énergie adaptés
     *  - URGENCE_VITALE -> le robot ignore toute autre tâche
     *
     */
    public void desinfecter(String zone, NiveauCriticite niveau)
            throws RobotException, AuthenticationException {

        if (!enMarche) {
            throw new RobotException("Le robot doit être démarré pour désinfecter.");
        }

        // Vérification sécurité pour les zones sensibles
        if (estZoneSecurisee(zone)) {
            verifierAuthentification(); // Lève AuthenticationException si non authentifié
        }

        verifierEnergie(niveau.getEnergieConsommee());
        verifierMaintenance();

        // Choix du produit selon le niveau de criticité
        this.produitUtilise = choisirProduit(niveau);
        this.zoneCible      = zone;
        this.niveauCriticite = niveau;
        this.enDesinfection  = true;

        ajouterHistorique("🧹 Début désinfection [" + niveau.getLibelle() + "] : "
                + zone + " avec " + produitUtilise);

        // Simulation de la durée de désinfection
        consommerEnergie(niveau.getEnergieConsommee());
        this.heuresUtilisation++;

        // Fin de la désinfection
        this.enDesinfection  = false;
        this.zonesDesinfectees++;
        this.missionActuelle = "Désinfection terminée : " + zone;

        ajouterHistorique("Désinfection terminée : " + zone
                + " (" + zonesDesinfectees + " zones traitées au total)");

        // En cas d'urgence vitale, signaler via le réseau si connecté
        if (niveau == NiveauCriticite.URGENCE_VITALE && connecte) {
            envoyerDonnees("ALERTE_TERMINÉE|Zone=" + zone + "|Statut=Désinfectée");
        }
    }

    // Implémentation de effectuerTache() requise par Robot (classe abstraite).
    @Override
    public void effectuerTache() throws RobotException {
        if (!enMarche) {
            throw new RobotException("Le robot doit être démarré pour effectuer une tâche.");
        }
        if (zoneCible == null) {
            ajouterHistorique("En attente d'une mission de désinfection");
            System.out.println("Robot " + id + " en attente de mission.");
            return;
        }
        try {
            desinfecter(zoneCible, niveauCriticite);
        } catch (AuthenticationException e) {
            ajouterHistorique("Tâche bloquée : " + e.getMessage());
            throw e;
        }
    }

    // Méthodes utilitaires privées

    // Détermine si une zone nécessite une authentification.
    private boolean estZoneSecurisee(String zone) {
        String zoneLower = zone.toLowerCase();
        for (String zs : ZONES_SECURISEES) {
            if (zoneLower.contains(zs)) return true;
        }
        return false;
    }

    // Choisit le produit de désinfection adapté au niveau de criticité.
    private String choisirProduit(NiveauCriticite niveau) {
        switch (niveau) {
            case URGENCE_VITALE: return "UV-C haute intensité + HPV (peroxyde d'hydrogène)";
            case PRIORITAIRE:    return "Peroxyde d'hydrogène vaporisé (HPV)";
            default:             return "Désinfectant standard quaternaire d'ammonium";
        }
    }

    // Getters

    public String getZoneCible()              { return zoneCible; }
    public String getProduitUtilise()         { return produitUtilise; }
    public NiveauCriticite getNiveauCriticite() { return niveauCriticite; }
    public boolean isEnDesinfection()         { return enDesinfection; }
    public int getZonesDesinfectees()         { return zonesDesinfectees; }

    public void setZoneCible(String zone)               { this.zoneCible = zone; }
    public void setNiveauCriticite(NiveauCriticite niv) { this.niveauCriticite = niv; }

    // toString

    @Override
    public String toString() {
        return "RobotDesinfection [ID : " + id +
               ", Position : (" + x + "," + y + ")" +
               ", Énergie : " + energie + "%" +
               ", Heures : " + heuresUtilisation +
               ", Zone : " + (zoneCible != null ? zoneCible : "Aucune") +
               ", Criticité : " + niveauCriticite.getLibelle() +
               ", Zones traitées : " + zonesDesinfectees +
               ", Connecté : " + (connecte ? "Oui" : "Non") + "]";
    }
}
