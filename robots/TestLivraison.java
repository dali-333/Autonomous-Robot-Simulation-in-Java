package robots;

import exceptions.RobotException;

/**
 * Classe de test pour la Partie 1 du projet.
 */

public class TestLivraison {

    public static void main(String[] args) {
        System.out.println("-------------------------------------------");
        System.out.println("   TEST PARTIE 1 — Simulation de livraison");
        System.out.println("-------------------------------------------\n");

        // Création du robot
        RobotLivraison robot = new RobotLivraison("R2-D2", 0, 0);
        System.out.println("Robot créé : " + robot);

        // Test démarrage
        try {
            robot.demarrer();
            System.out.println("Robot démarré.");
        } catch (RobotException e) {
            System.out.println("X Échec démarrage : " + e.getMessage());
        }

        // Test connexion réseau
        try {
            robot.connecter("ResLogistique-5G");
            System.out.println("Connecté au réseau.");
        } catch (RobotException e) {
            System.out.println("X Échec connexion : " + e.getMessage());
        }

        // Test chargement d'un colis
        try {
            robot.chargerColis("23 rue de la Paix, Ariana");
            System.out.println("Colis chargé : " + robot);
        } catch (RobotException e) {
            System.out.println("X Échec chargement : " + e.getMessage());
        }

        // Test livraison (déplacement vers 10,20)
        try {
            System.out.println("\nDémarrage de la livraison vers (10, 20)...");
            robot.faireLivraison(10, 20);
            System.out.println("Livraison effectuée : " + robot);
        } catch (RobotException e) {
            System.out.println("X Échec livraison : " + e.getMessage());
        }

        // Test déplacement trop long (doit lever une exception)
        System.out.println("\nTest distance > 100 unités (doit échouer) :");
        try {
            robot.deplacer(500, 500);
        } catch (RobotException e) {
            System.out.println("Exception attendue : " + e.getMessage());
        }

        // Test énergie insuffisante
        System.out.println("\nTest énergie insuffisante :");
        robot.consommerEnergie(95); // Réduit l'énergie à presque 0
        try {
            robot.demarrer();
        } catch (RobotException e) {
            System.out.println("Exception attendue : " + e.getMessage());
        }

        // Recharge
        robot.recharger(50);
        System.out.println("\nRobot rechargé : " + robot);

        // Affichage de l'historique
        System.out.println("\n-------------------------------------------");
        System.out.println("   HISTORIQUE COMPLET DU ROBOT");
        System.out.println("-------------------------------------------");
        System.out.println(robot.getHistorique());
    }
}
