package robots.sante;

import exceptions.RobotException;
import robots.Robot;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestionnaire central de la flotte de robots hospitaliers.
 *
 * Cette classe travaille avec une ArrayList<Robot>, elle ne connaît pas le type exact de chaque robot. Elle appelle effectuerTache() ou arreter() sur tous les robots sans savoir si c'est un RobotDesinfection ou autre.
 * C'est le polymorphisme en action : même appel, comportements différents.
 *
 * RESPONSABILITÉS :
 *  1. Maintenir la liste des robots de la flotte
 *  2. Sélectionner le robot le plus apte pour une mission donnée
 *  3. Déclencher une alerte générale (arrêt des tâches secondaires)
 *  4. Fournir des statistiques sur la flotte
 */
public class GestionnaireHospitalier {

    // Attributs

    // Flotte complète de robots (polymorphisme : stocke tous les types)
    private ArrayList<Robot> flotte;
    private String nomHopital;
    private boolean alerteGeneraleActive;

    // Constructeur

    public GestionnaireHospitalier(String nomHopital) {
        this.nomHopital = nomHopital;
        this.flotte = new ArrayList<>();
        this.alerteGeneraleActive = false;
    }

    // Gestion de la flotte

    public void ajouterRobot(Robot robot) {
        flotte.add(robot);
        System.out.println("[Gestionnaire] Robot ajouté : " + robot.getId());
    }

    public void retirerRobot(String id) {
        flotte.removeIf(r -> r.getId().equals(id));
    }

    // Sélection intelligente du robot

    /**
     * Sélectionne le robot le plus apte à remplir une mission selon son niveau de criticité.
     *
     *  - Filtre les robots de type RobotDesinfection (en marche, non occupés)
     *  - Pour une URGENCE_VITALE → prend celui avec le plus d'énergie
     *  - Pour PRIORITAIRE/ROUTINE → prend le premier disponible avec énergie suffisante
     */
    public RobotDesinfection selectionnerRobot(NiveauCriticite niveau) {
        RobotDesinfection meilleurCandidat = null;
        int meilleureEnergie = -1;

        for (Robot robot : flotte) {
            // Polymorphisme : vérifier si c'est bien un RobotDesinfection
            if (!(robot instanceof RobotDesinfection)) continue;

            RobotDesinfection rd = (RobotDesinfection) robot;

            // Le robot doit être en marche, pas en désinfection, et avoir assez d'énergie
            if (!rd.isEnMarche()) continue;
            if (rd.isEnDesinfection()) continue;
            if (rd.getEnergie() < niveau.getEnergieConsommee()) continue;

            // Pour une urgence vitale, choisir celui avec le plus d'énergie
            if (niveau == NiveauCriticite.URGENCE_VITALE) {
                if (rd.getEnergie() > meilleureEnergie) {
                    meilleureEnergie = rd.getEnergie();
                    meilleurCandidat = rd;
                }
            } else {
                // Pour routine/prioritaire, le premier disponible suffit
                return rd;
            }
        }
        return meilleurCandidat;
    }

    // Alerte générale

    /**
     * Déclenche une alerte générale : arrête toutes les tâches secondaires (ROUTINE et PRIORITAIRE) pour libérer de l'énergie et des ressources.
     * Les tâches URGENCE_VITALE en cours ne sont pas interrompues.
     *
     * Appelle arreter() sur chaque robot sans connaître son type exact.
     */
    public void alerteGenerale() {
        this.alerteGeneraleActive = true;
        System.out.println("\nALERTE GÉNÉRALE DÉCLENCHÉE — " + nomHopital);
        System.out.println("Arrêt de toutes les activités secondaires...\n");

        for (Robot robot : flotte) {
            if (robot instanceof RobotDesinfection) {
                RobotDesinfection rd = (RobotDesinfection) robot;
                // On n'interrompt pas une urgence vitale en cours
                if (rd.isEnDesinfection() &&
                    rd.getNiveauCriticite() == NiveauCriticite.URGENCE_VITALE) {
                    System.out.println("  → " + rd.getId() +
                            " : maintenu en service (urgence vitale)");
                    continue;
                }
            }
            // Arrêt de toutes les autres activités (polymorphisme sur arreter())
            if (robot.isEnMarche()) {
                robot.arreter();
                System.out.println("  → " + robot.getId() + " : arrêté");
            }
        }
    }

    public void leverAlerteGenerale() throws RobotException {
        this.alerteGeneraleActive = false;
        System.out.println("\nAlerte générale levée — reprise des activités normales");
        for (Robot robot : flotte) {
            try {
                if (!robot.isEnMarche()) {
                    robot.demarrer();
                    System.out.println("  → " + robot.getId() + " : redémarré");
                }
            } catch (RobotException e) {
                System.out.println("  → " + robot.getId() +
                        " : impossible de redémarrer (" + e.getMessage() + ")");
            }
        }
    }

    // Statistiques de la flotte

    // Affiche un rapport complet sur l'état de la flotte.
    public void afficherEtatFlotte() {
        System.out.println("\n-------------------------------------------");
        System.out.println("  ÉTAT DE LA FLOTTE — " + nomHopital);
        System.out.println("-------------------------------------------");
        System.out.println("  Alerte générale : " + (alerteGeneraleActive ? "ACTIVE" : "Inactive"));
        System.out.println("  Robots enregistrés : " + flotte.size());
        System.out.println();

        // Polymorphisme : toString() adapté selon le type de chaque robot
        for (Robot robot : flotte) {
            System.out.println("  " + robot.toString());
        }
        System.out.println("-------------------------------------------\n");
    }

    public ArrayList<Robot> getFlotte() { return flotte; }

    public List<RobotDesinfection> getRobotsDesinfection() {
        List<RobotDesinfection> liste = new ArrayList<>();
        for (Robot r : flotte) {
            if (r instanceof RobotDesinfection) {
                liste.add((RobotDesinfection) r);
            }
        }
        return liste;
    }

    public String getNomHopital()         { return nomHopital; }
    public boolean isAlerteGeneraleActive() { return alerteGeneraleActive; }
}
