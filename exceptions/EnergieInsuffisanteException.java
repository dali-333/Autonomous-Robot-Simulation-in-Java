package exceptions;

/**
 * Exception levée lorsque le robot ne dispose pas d'assez d'énergie pour effectuer l'action demandée.
 * Hérite de RobotException (qui hérite de Exception).
 */

public class EnergieInsuffisanteException extends RobotException {

    private int energieActuelle;
    private int energieRequise;

    /**
     * @param energieActuelle Niveau d'énergie actuel du robot (en %).
     * @param energieRequise  Niveau d'énergie nécessaire pour l'action (en %).
     */
    public EnergieInsuffisanteException(int energieActuelle, int energieRequise) {
        super("Énergie insuffisante : " + energieActuelle + "% disponible, "
                + energieRequise + "% requis.");
        this.energieActuelle = energieActuelle;
        this.energieRequise = energieRequise;
    }

    public int getEnergieActuelle() { return energieActuelle; }
    public int getEnergieRequise()  { return energieRequise; }
}
