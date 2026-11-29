package interfaces;

import exceptions.RobotException;

public interface Connectable {

    /**
     * Connecte le robot à un réseau donné.
     * @param reseau Nom ou identifiant du réseau cible.
     * @throws RobotException si la connexion échoue (énergie insuffisante, etc.).
     */
    void connecter(String reseau) throws RobotException;

    /**
     * Déconnecte le robot du réseau actuel.
     */
    void deconnecter();

    /**
     * Envoie des données via le réseau connecté.
     * @param donnees Les données à transmettre (texte, JSON, etc.).
     * @throws RobotException si le robot n'est pas connecté ou manque d'énergie.
     */
    void envoyerDonnees(String donnees) throws RobotException;
}
