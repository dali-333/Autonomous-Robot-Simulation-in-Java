package exceptions;

/**
 * Exception levée lors d'un échec d'authentification sur un robot de santé.
 * Utilisée pour protéger les actions sensibles (accès pharmacie, données patient...).
 * Hérite de RobotException.
 */

public class AuthenticationException extends RobotException {

    /**
     * @param message Description de l'échec d'authentification.
     */
    public AuthenticationException(String message) {
        super("Erreur d'authentification : " + message);
    }
}
