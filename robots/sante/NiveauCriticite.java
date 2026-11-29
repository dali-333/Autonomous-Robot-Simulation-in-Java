package robots.sante;

/**
 * Énumération représentant le niveau de criticité d'une mission médicale.
 *
 * Niveaux disponibles :
 *  - ROUTINE       : tâche standard planifiée (nettoyage préventif d'une chambre vide)
 *  - PRIORITAIRE   : tâche importante non urgente (salle opératoire avant intervention)
 *  - URGENCE_VITALE : situation critique — le robot abandonne tout pour cette mission
 */
public enum NiveauCriticite {

    ROUTINE(10, "Routine"),
    PRIORITAIRE(20, "Prioritaire"),
    URGENCE_VITALE(35, "Urgence Vitale");

    private final int energieConsommee;

    private final String libelle;

    NiveauCriticite(int energieConsommee, String libelle) {
        this.energieConsommee = energieConsommee;
        this.libelle = libelle;
    }

    public int getEnergieConsommee() { return energieConsommee; }
    public String getLibelle()       { return libelle; }

    @Override
    public String toString() { return libelle; }
}
