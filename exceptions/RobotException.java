package exceptions;

/**
 * Exception de base pour toutes les erreurs liées aux robots.
 * Toutes les exceptions personnalisées du projet héritent de cette classe.
 * Elle hérite elle-même de Exception (checked exception), ce qui oblige le développeur à la gérer explicitement (try/catch ou throws).
 */

public class RobotException extends Exception {

    /**
     * Constructeur avec message d'erreur.
     * @param message Description de l'erreur survenue.
     */
    public RobotException(String message) {
        super(message); // Transmet le message à la classe parente Exception
    }
}
