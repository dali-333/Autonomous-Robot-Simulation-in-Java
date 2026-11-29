package robots.sante;

import exceptions.AuthenticationException;
import exceptions.RobotException;
import robots.RobotConnecte;

/**
 * Classe abstraite représentant un robot médical sécurisé.
 */
public abstract class RobotSante extends RobotConnecte {

    // Attributs

    private String codeAcces;
    protected boolean authentifie;
    protected String missionActuelle;

    // Constructeur

    public RobotSante(String id, int x, int y, String codeAcces) {
        super(id, x, y);
        this.codeAcces    = codeAcces;
        this.authentifie  = false;
        this.missionActuelle = "Aucune";
    }

    // Méthodes de sécurité

    /**
     * Authentifie l'opérateur avec le code fourni.
     * Si le code est correct, l'état "authentifie" passe à true.
     */
    public void authentifier(String code) throws AuthenticationException {
        if (!this.codeAcces.equals(code)) {
            ajouterHistorique("Tentative d'authentification échouée");
            throw new AuthenticationException("Code incorrect pour le robot " + id);
        }
        this.authentifie = true;
        ajouterHistorique("Authentification réussie");
    }

    // Révoque l'authentification (déconnecte l'opérateur).
    public void revoquerAuthentification() {
        this.authentifie = false;
        ajouterHistorique("Authentification révoquée");
    }

    // Vérifie que l'opérateur est authentifié.
    protected void verifierAuthentification() throws AuthenticationException {
        if (!authentifie) {
            throw new AuthenticationException(
                    "Authentification requise pour cette action sur " + id);
        }
    }

    /**
     * Déplace le robot vers (x, y).
     * Implémentation commune à tous les robots de santé : distance max 150 unités, 0.4% d'énergie par unité.
     */
    @Override
    public void deplacer(int x, int y) throws RobotException {
        double distance = Math.sqrt(Math.pow(x - this.x, 2) + Math.pow(y - this.y, 2));

        if (distance > 150) {
            throw new RobotException("Distance hors limite hospitalière : " +
                    String.format("%.1f", distance) + " unités (max : 150).");
        }

        int energieNecessaire = (int) Math.ceil(distance * 0.4);
        verifierEnergie(energieNecessaire);
        verifierMaintenance();

        consommerEnergie(energieNecessaire);
        this.heuresUtilisation += (int) Math.ceil(distance / 10.0);
        ajouterHistorique(String.format(
                "Déplacement vers (%d,%d) — %.1f unités", x, y, distance));
        this.x = x;
        this.y = y;
    }

    // Getters

    public boolean isAuthentifie()     { return authentifie; }
    public String getMissionActuelle() { return missionActuelle; }

    public void setMissionActuelle(String mission) {
        this.missionActuelle = mission;
        ajouterHistorique("Nouvelle mission assignée : " + mission);
    }
}
