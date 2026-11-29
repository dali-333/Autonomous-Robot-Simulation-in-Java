package robots;

// import exceptions.EnergieInsuffisanteException;
import exceptions.RobotException;
import interfaces.Connectable;

public abstract class RobotConnecte extends Robot implements Connectable {

    // Attributs
    protected boolean connecte;
    protected String reseauConnecte;

    // Constructeur
    public RobotConnecte(String id, int x, int y) {
        super(id, x, y);
        this.connecte = false;       // Déconnecté par défaut
        this.reseauConnecte = null;  // Aucun réseau associé
    }

    // Implémentation de l'interface Connectable
    @Override
    public void connecter(String reseau) throws RobotException {
        verifierEnergie(5); // Lève EnergieInsuffisanteException si < 5%
        this.reseauConnecte = reseau;
        this.connecte = true;
        consommerEnergie(5);
        ajouterHistorique("Connexion au réseau : " + reseau);
    }

    @Override
    public void deconnecter() {
        ajouterHistorique("Déconnexion du réseau : " + reseauConnecte);
        this.connecte = false;
        this.reseauConnecte = null;
    }

    @Override
    public void envoyerDonnees(String donnees) throws RobotException {
        if (!connecte) {
            throw new RobotException("Le robot n'est pas connecté à un réseau.");
        }
        verifierEnergie(3); // Lève EnergieInsuffisanteException si < 3%
        consommerEnergie(3);
        ajouterHistorique("Données envoyées via " + reseauConnecte + " : " + donnees);
    }

    // Getters

    public boolean isConnecte()        { return connecte; }
    public String getReseauConnecte()  { return reseauConnecte; }
}
