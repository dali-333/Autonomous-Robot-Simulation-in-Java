package robots;

// import exceptions.EnergieInsuffisanteException;
import exceptions.RobotException;

import java.util.Scanner;

public class RobotLivraison extends RobotConnecte {

    // Constantes
    private static final int ENERGIE_LIVRAISON = 15;
    private static final int ENERGIE_CHARGEMENT = 5;

    // Attributs

    private int colisActuel;
    private String destination;
    private boolean enLivraison;

    // Constructeur
    public RobotLivraison(String id, int x, int y) {
        super(id, x, y);
        this.colisActuel   = 0;     // Pas de colis au départ
        this.destination   = null;
        this.enLivraison   = false;
    }

    // Méthodes principales

    /**
     * Charge un colis pour une destination donnée.
     *
     * Pré-conditions :
     *  - Le robot ne doit pas être en livraison
     *  - Il ne doit pas avoir de colis déjà chargé
     *  - Il doit avoir assez d'énergie (ENERGIE_CHARGEMENT = 5%)
     *
     */
    public void chargerColis(String destination) throws RobotException {
        if (enLivraison) {
            throw new RobotException("Le robot est déjà en livraison.");
        }
        if (colisActuel != 0) {
            throw new RobotException("Le robot a déjà un colis chargé.");
        }
        verifierEnergie(ENERGIE_CHARGEMENT);
        this.colisActuel  = 1;
        this.destination  = destination;
        this.enLivraison  = true;
        consommerEnergie(ENERGIE_CHARGEMENT);
        ajouterHistorique("Colis chargé → destination : " + destination);
    }

    public void faireLivraison(int destX, int destY) throws RobotException {
        deplacer(destX, destY);
        // Livraison effectuée : on réinitialise l'état du robot
        this.colisActuel = 0;
        this.enLivraison = false;
        ajouterHistorique("Livraison terminée à " + destination);
        this.destination = null;
    }

    /**
     * Orchestre le comportement complet du robot :
     *  - S'il est en livraison : demande les coords et livre
     *  - Sinon : propose de charger un nouveau colis
     *
     * Dans la version GUI, cette logique est gérée par l'interface graphique.
     *
     */
    @Override
    public void effectuerTache() throws RobotException {
        if (!enMarche) {
            throw new RobotException("Le robot doit être démarré pour effectuer une tâche.");
        }

        Scanner scanner = new Scanner(System.in);

        if (enLivraison) {
            System.out.print("Coordonnée X de la destination : ");
            int destX = scanner.nextInt();
            System.out.print("Coordonnée Y de la destination : ");
            int destY = scanner.nextInt();
            faireLivraison(destX, destY);
        } else {
            System.out.print("Voulez-vous charger un nouveau colis ? (oui/non) : ");
            String reponse = scanner.next();
            if (reponse.equalsIgnoreCase("oui")) {
                verifierEnergie(ENERGIE_LIVRAISON); // Vérifie l'énergie globale
                System.out.print("Destination du colis : ");
                scanner.nextLine(); // Consomme le retour à la ligne
                String dest = scanner.nextLine();
                chargerColis(dest);
            } else {
                ajouterHistorique("En attente de colis");
                System.out.println("Robot en attente.");
            }
        }
    }

    /**
     * Déplace le robot vers (x, y) en calculant la distance.
     *
     *  - Distance max autorisée : 100 unités
     *  - Consommation : 0.3% d'énergie par unité de distance
     *  - Durée : 1 heure par 10 unités de distance parcourues
    */
    @Override
    public void deplacer(int x, int y) throws RobotException {
        // Calcul de la distance euclidienne : sqrt((x2-x1)² + (y2-y1)²)
        double distance = Math.sqrt(Math.pow(x - this.x, 2) + Math.pow(y - this.y, 2));

        if (distance > 100) {
            throw new RobotException("Distance trop grande : " +
                    String.format("%.1f", distance) + " unités (max : 100).");
        }

        // Vérifications avant déplacement
        int energieNecessaire = (int) Math.ceil(distance * 0.3);
        verifierEnergie(energieNecessaire);
        verifierMaintenance();

        // Mise à jour de l'état du robot
        consommerEnergie(energieNecessaire);
        this.heuresUtilisation += (int) Math.ceil(distance / 10.0);
        ajouterHistorique(String.format(
                "Déplacement de (%d,%d) vers (%d,%d) — distance : %.1f unités",
                this.x, this.y, x, y, distance));

        this.x = x;
        this.y = y;
    }

    // Getters
    public int getColisActuel()    { return colisActuel; }
    public String getDestination() { return destination; }
    public boolean isEnLivraison() { return enLivraison; }

    // toString
    @Override
    public String toString() {
        return "RobotLivraison [ID : " + id +
               ", Position : (" + x + "," + y + ")" +
               ", Énergie : " + energie + "%" +
               ", Heures : " + heuresUtilisation +
               ", Colis : " + colisActuel +
               ", Destination : " + (destination != null ? destination : "Aucune") +
               ", Connecté : " + (connecte ? "Oui" : "Non") + "]";
    }
}
