package exceptions;

/**
 * Exception levée lorsque le robot a dépassé 100 heures d'utilisation et nécessite une maintenance avant de continuer à fonctionner.
 * Hérite de RobotException.
 */
public class MaintenanceRequiseException extends RobotException {

    private int heuresUtilisation;

    /**
     * @param heuresUtilisation Nombre d'heures d'utilisation actuelles du robot.
     */
    public MaintenanceRequiseException(int heuresUtilisation) {
        super("Maintenance requise : le robot a atteint " + heuresUtilisation
                + " heures d'utilisation (limite : 100h).");
        this.heuresUtilisation = heuresUtilisation;
    }

    public int getHeuresUtilisation() { return heuresUtilisation; }
}
