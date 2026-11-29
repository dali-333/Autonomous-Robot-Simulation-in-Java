package robots;

import exceptions.EnergieInsuffisanteException;
import exceptions.MaintenanceRequiseException;
import exceptions.RobotException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe abstraite représentant un robot générique.
*/
public abstract class Robot {

    // Attributs (protected = accessible aux sous-classes)
    protected String id;
    protected int x;
    protected int y;
    protected int energie;
    protected int heuresUtilisation;
    protected boolean enMarche;
    protected List<String> historiqueActions;

    // Formatter pour afficher la date/heure dans les logs
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm:ss",
                    java.util.Locale.FRENCH);

    // Constructeur

    public Robot(String id, int x, int y) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.energie = 100;          // Batterie pleine par défaut
        this.heuresUtilisation = 0;
        this.enMarche = false;       // Le robot démarre éteint
        this.historiqueActions = new ArrayList<>();
        ajouterHistorique("Robot créé");
    }

    // Méthodes concrètes

    public void ajouterHistorique(String action) {
        String horodatage = LocalDateTime.now().format(FORMATTER);
        historiqueActions.add(horodatage + " - " + action);
    }

    public void verifierEnergie(int energieRequise) throws EnergieInsuffisanteException {
        if (this.energie < energieRequise) {
            throw new EnergieInsuffisanteException(this.energie, energieRequise);
        }
    }

    public void verifierMaintenance() throws MaintenanceRequiseException {
        if (this.heuresUtilisation >= 100) {
            throw new MaintenanceRequiseException(this.heuresUtilisation);
        }
    }

    public void demarrer() throws RobotException {
        if (this.energie < 10) {
            throw new EnergieInsuffisanteException(this.energie, 10);
        }
        this.enMarche = true;
        ajouterHistorique("Démarrage du robot");
    }

    public void arreter() {
        this.enMarche = false;
        ajouterHistorique("Arrêt du robot");
    }

    public void consommerEnergie(int quantite) {
        this.energie = Math.max(0, this.energie - quantite);
    }

    public void recharger(int quantite) {
        this.energie = Math.min(100, this.energie + quantite);
        ajouterHistorique("Recharge de " + quantite + "% → énergie : " + this.energie + "%");
    }

    public String getHistorique() {
        StringBuilder sb = new StringBuilder();
        for (String action : historiqueActions) {
            sb.append(action).append("\n");
        }
        return sb.toString();
    }

    // Méthodes abstraites (à implémenter dans les classes filles)

    public abstract void deplacer(int x, int y) throws RobotException;

    public abstract void effectuerTache() throws RobotException;

    // Getters

    public String getId()               { return id; }
    public int getX()                   { return x; }
    public int getY()                   { return y; }
    public int getEnergie()             { return energie; }
    public int getHeuresUtilisation()   { return heuresUtilisation; }
    public boolean isEnMarche()         { return enMarche; }
    public List<String> getHistoriqueActions() { return historiqueActions; }

    // toString

    @Override
    public String toString() {
        return getClass().getSimpleName() +
               " [ID : " + id +
               ", Position : (" + x + "," + y + ")" +
               ", Énergie : " + energie + "%" +
               ", Heures : " + heuresUtilisation +
               ", En marche : " + (enMarche ? "Oui" : "Non") + "]";
    }
}
