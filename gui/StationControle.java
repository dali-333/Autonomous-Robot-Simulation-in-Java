package gui;

import exceptions.AuthenticationException;
import exceptions.RobotException;
import robots.Robot;
import robots.sante.GestionnaireHospitalier;
import robots.sante.NiveauCriticite;
import robots.sante.RobotDesinfection;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * ORGANISATION DE L'INTERFACE :
 * 
 * BANDEAU TITRE + BOUTON ALERTE GÉNÉRALE
 * GRILLE (carte) | CENTRE DE COMMANDE
 * Position robots | Formulaires d'action
 * Énergie / état
 * CONSOLE DE MONITORING (logs défilants)
 */
public class StationControle extends JFrame {

    // Couleurs de la charte graphique
    private static final Color FOND_PRINCIPAL    = new Color(15, 20, 40);
    private static final Color FOND_PANNEAU      = new Color(22, 33, 62);
    private static final Color FOND_CARTE        = new Color(10, 15, 30);
    private static final Color ACCENT_BLEU       = new Color(52, 152, 219);
    private static final Color VERT_OK           = new Color(0, 184, 148);
    private static final Color ORANGE_WARN       = new Color(253, 203, 110);
    private static final Color ROUGE_URGENCE     = new Color(214, 48, 49);
    private static final Color TEXTE_CLAIR       = new Color(220, 230, 255);
    private static final Color TEXTE_GRIS        = new Color(120, 140, 180);
    private static final Color BORDURE            = new Color(40, 60, 100);

    // Modèle de données
    private GestionnaireHospitalier gestionnaire;

    // Composants principaux
    private JTextArea consoleLog;
    private JPanel panneauCarte;
    private JLabel labelStatutAlerte;
    private JPanel panneauRobotsCards;
    private Timer timerRefresh;

    // Composants du formulaire de commande
    private JComboBox<String> comboRobots;
    private JTextField champZone;
    private JComboBox<NiveauCriticite> comboCriticite;
    private JPasswordField champCodeAcces;
    private JTextField champDestX;
    private JTextField champDestY;

    // Constructeur

    public StationControle(GestionnaireHospitalier gestionnaire) {
        this.gestionnaire = gestionnaire;
        initialiserFenetre();
        construireInterface();
        demarrerRefreshAuto();
        log("Station de contrôle démarrée — " + gestionnaire.getNomHopital());
    }

    // Initialisation de la fenêtre

    private void initialiserFenetre() {
        setTitle("Station de Contrôle Médicale — " + gestionnaire.getNomHopital());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(FOND_PRINCIPAL);
        setLayout(new BorderLayout(8, 8));
    }

    // Construction de l'interface

    private void construireInterface() {
        // Bandeau titre en haut
        add(creerBandeau(), BorderLayout.NORTH);

        // Panneau central : carte (gauche) + commandes (droite)
        JSplitPane splitCentral = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                creerPanneauCarte(),
                creerPanneauCommandes()
        );
        splitCentral.setDividerLocation(580);
        splitCentral.setDividerSize(4);
        splitCentral.setBorder(null);
        splitCentral.setBackground(FOND_PRINCIPAL);
        add(splitCentral, BorderLayout.CENTER);

        // Console de monitoring en bas
        add(creerConsoleMonitoring(), BorderLayout.SOUTH);
    }

    // BANDEAU TITRE

    private JPanel creerBandeau() {
        JPanel bandeau = new JPanel(new BorderLayout(15, 0));
        bandeau.setBackground(new Color(8, 15, 35));
        bandeau.setBorder(new EmptyBorder(12, 20, 12, 20));

        // Titre
        JLabel titre = new JLabel("STATION DE CONTRÔLE MÉDICALE");
        titre.setFont(new Font("Arial", Font.BOLD, 20));
        titre.setForeground(ACCENT_BLEU);

        // Sous-titre
        JLabel sousTitre = new JLabel(gestionnaire.getNomHopital().toUpperCase());
        sousTitre.setFont(new Font("Arial", Font.PLAIN, 12));
        sousTitre.setForeground(TEXTE_GRIS);

        JPanel titrePanel = new JPanel(new GridLayout(2, 1));
        titrePanel.setBackground(new Color(8, 15, 35));
        titrePanel.add(titre);
        titrePanel.add(sousTitre);
        bandeau.add(titrePanel, BorderLayout.WEST);

        // Statut alerte
        labelStatutAlerte = new JLabel("● SYSTÈME NOMINAL");
        labelStatutAlerte.setFont(new Font("Arial", Font.BOLD, 13));
        labelStatutAlerte.setForeground(VERT_OK);
        bandeau.add(labelStatutAlerte, BorderLayout.CENTER);

        // Bouton alerte générale
        JButton btnAlerte = creerBouton("ALERTE GÉNÉRALE", ROUGE_URGENCE);
        btnAlerte.setPreferredSize(new Dimension(180, 45));
        btnAlerte.addActionListener(e -> declencherAlerteGenerale());
        bandeau.add(btnAlerte, BorderLayout.EAST);

        return bandeau;
    }

    // PANNEAU CARTE

    private JPanel creerPanneauCarte() {
        JPanel conteneur = new JPanel(new BorderLayout(0, 8));
        conteneur.setBackground(FOND_PRINCIPAL);
        conteneur.setBorder(new EmptyBorder(8, 8, 4, 4));

        JLabel titre = new JLabel("TABLEAU DE BORD - ROBOTS");
        titre.setFont(new Font("Arial", Font.BOLD, 13));
        titre.setForeground(TEXTE_CLAIR);
        titre.setBorder(new EmptyBorder(0, 0, 6, 0));
        conteneur.add(titre, BorderLayout.NORTH);

        // Grille visuelle de position
        panneauCarte = new CarteRobots();
        panneauCarte.setBackground(FOND_CARTE);
        panneauCarte.setBorder(BorderFactory.createLineBorder(BORDURE, 1));

        // Cartes d'état individuelles des robots
        panneauRobotsCards = new JPanel();
        panneauRobotsCards.setLayout(new BoxLayout(panneauRobotsCards, BoxLayout.Y_AXIS));
        panneauRobotsCards.setBackground(FOND_PRINCIPAL);

        JScrollPane scrollCards = new JScrollPane(panneauRobotsCards);
        scrollCards.setBackground(FOND_PRINCIPAL);
        scrollCards.setBorder(null);
        scrollCards.getViewport().setBackground(FOND_PRINCIPAL);

        JSplitPane splitCarte = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                panneauCarte, scrollCards);
        splitCarte.setDividerLocation(300);
        splitCarte.setDividerSize(4);
        splitCarte.setBorder(null);
        conteneur.add(splitCarte, BorderLayout.CENTER);

        rafraichirCarteEtCards();
        return conteneur;
    }

    /**
     * Sous-classe pour dessiner la grille avec les robots positionnés.
     */
    private class CarteRobots extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            int cols = 20, rows = 15;
            int cellW = w / cols, cellH = h / rows;

            // Grille de fond
            g2.setColor(new Color(30, 45, 70));
            for (int c = 0; c <= cols; c++)
                g2.drawLine(c * cellW, 0, c * cellW, h);
            for (int r = 0; r <= rows; r++)
                g2.drawLine(0, r * cellH, w, r * cellH);

            // Dessiner chaque robot
            List<RobotDesinfection> robots = gestionnaire.getRobotsDesinfection();
            for (RobotDesinfection rd : robots) {
                // Coordonnées normalisées sur la grille (max ~200)
                int gx = Math.min(rd.getX() / 10, cols - 1);
                int gy = Math.min(rd.getY() / 10, rows - 1);

                int px = gx * cellW + cellW / 2;
                int py = gy * cellH + cellH / 2;

                // Couleur selon l'énergie
                Color couleurRobot = rd.getEnergie() > 50 ? VERT_OK
                        : rd.getEnergie() > 20 ? ORANGE_WARN : ROUGE_URGENCE;

                // Cercle principal
                g2.setColor(couleurRobot);
                g2.fillOval(px - 14, py - 14, 28, 28);

                // Halo pour urgence vitale
                if (rd.getNiveauCriticite() == NiveauCriticite.URGENCE_VITALE
                        && rd.isEnDesinfection()) {
                    g2.setColor(new Color(214, 48, 49, 80));
                    g2.fillOval(px - 22, py - 22, 44, 44);
                }

                // ID du robot
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 9));
                FontMetrics fm = g2.getFontMetrics();
                String label = rd.getId().length() > 8
                        ? rd.getId().substring(0, 7) : rd.getId();
                g2.drawString(label, px - fm.stringWidth(label) / 2, py + 4);

                // Énergie sous le robot
                g2.setColor(TEXTE_GRIS);
                g2.setFont(new Font("Arial", Font.PLAIN, 8));
                String energie = rd.getEnergie() + "%";
                g2.drawString(energie, px - fm.stringWidth(energie) / 2 + 2, py + 22);
            }

            // Légende
            g2.setFont(new Font("Arial", Font.PLAIN, 9));
            g2.setColor(VERT_OK);
            g2.fillOval(8, h - 20, 8, 8); g2.setColor(TEXTE_GRIS);
            g2.drawString(">50%", 20, h - 13);
            g2.setColor(ORANGE_WARN);
            g2.fillOval(55, h - 20, 8, 8); g2.setColor(TEXTE_GRIS);
            g2.drawString("20-50%", 67, h - 13);
            g2.setColor(ROUGE_URGENCE);
            g2.fillOval(115, h - 20, 8, 8); g2.setColor(TEXTE_GRIS);
            g2.drawString("<20%", 127, h - 13);
        }
    }

    /** Rafraîchit la grille et les cartes individuelles */
    private void rafraichirCarteEtCards() {
        if (panneauCarte != null) panneauCarte.repaint();

        if (panneauRobotsCards == null) return;
        panneauRobotsCards.removeAll();

        for (Robot robot : gestionnaire.getFlotte()) {
            panneauRobotsCards.add(creerCarteRobot(robot));
            panneauRobotsCards.add(Box.createVerticalStrut(4));
        }
        panneauRobotsCards.revalidate();
        panneauRobotsCards.repaint();
        mettreAJourComboRobots();
    }

    private JPanel creerCarteRobot(Robot robot) {
        JPanel carte = new JPanel(new BorderLayout(8, 4));
        carte.setBackground(FOND_PANNEAU);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        carte.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        // Identifiant + statut
        String statut = robot.isEnMarche() ? "● EN MARCHE" : "○ ÉTEINT";
        Color couleurStatut = robot.isEnMarche() ? VERT_OK : TEXTE_GRIS;

        JLabel lblId = new JLabel(robot.getId());
        lblId.setFont(new Font("Arial", Font.BOLD, 13));
        lblId.setForeground(TEXTE_CLAIR);

        JLabel lblStatut = new JLabel(statut);
        lblStatut.setFont(new Font("Arial", Font.BOLD, 10));
        lblStatut.setForeground(couleurStatut);

        JPanel entete = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        entete.setBackground(FOND_PANNEAU);
        entete.add(lblId);
        entete.add(lblStatut);
        carte.add(entete, BorderLayout.NORTH);

        // Barre d'énergie
        JPanel barreEnergie = creerBarreEnergie(robot.getEnergie());
        carte.add(barreEnergie, BorderLayout.CENTER);

        // Infos supplémentaires
        String infos = String.format("Position : (%d,%d)  |  Heures : %dh",
                robot.getX(), robot.getY(), robot.getHeuresUtilisation());

        if (robot instanceof RobotDesinfection) {
            RobotDesinfection rd = (RobotDesinfection) robot;
            infos += "  |  " + rd.getNiveauCriticite().getLibelle();
            if (rd.getZoneCible() != null)
                infos += "  |  Zone : " + rd.getZoneCible();
        }

        JLabel lblInfos = new JLabel(infos);
        lblInfos.setFont(new Font("Arial", Font.PLAIN, 10));
        lblInfos.setForeground(TEXTE_GRIS);
        carte.add(lblInfos, BorderLayout.SOUTH);

        return carte;
    }

    private JPanel creerBarreEnergie(int energie) {
        JPanel conteneur = new JPanel(new BorderLayout(6, 0));
        conteneur.setBackground(FOND_PANNEAU);

        JLabel label = new JLabel("Énergie");
        label.setFont(new Font("Arial", Font.PLAIN, 10));
        label.setForeground(TEXTE_GRIS);
        label.setPreferredSize(new Dimension(50, 14));

        JProgressBar barre = new JProgressBar(0, 100);
        barre.setValue(energie);
        barre.setStringPainted(true);
        barre.setString(energie + "%");
        barre.setFont(new Font("Arial", Font.BOLD, 10));
        barre.setBackground(new Color(30, 45, 70));

        Color couleur = energie > 50 ? VERT_OK : energie > 20 ? ORANGE_WARN : ROUGE_URGENCE;
        barre.setForeground(couleur);
        barre.setBorder(BorderFactory.createLineBorder(BORDURE));

        conteneur.add(label, BorderLayout.WEST);
        conteneur.add(barre, BorderLayout.CENTER);
        return conteneur;
    }

    // CENTRE DE COMMANDE

    private JPanel creerPanneauCommandes() {
        JPanel conteneur = new JPanel(new BorderLayout(0, 8));
        conteneur.setBackground(FOND_PRINCIPAL);
        conteneur.setBorder(new EmptyBorder(8, 4, 4, 8));

        JLabel titre = new JLabel("CENTRE DE COMMANDE");
        titre.setFont(new Font("Arial", Font.BOLD, 13));
        titre.setForeground(TEXTE_CLAIR);
        conteneur.add(titre, BorderLayout.NORTH);

        JPanel formulaires = new JPanel();
        formulaires.setLayout(new BoxLayout(formulaires, BoxLayout.Y_AXIS));
        formulaires.setBackground(FOND_PRINCIPAL);

        // Section 1 : Démarrer / Arrêter
        formulaires.add(creerSectionDemarrage());
        formulaires.add(Box.createVerticalStrut(8));

        // Section 2 : Affecter une mission de désinfection
        formulaires.add(creerSectionMission());
        formulaires.add(Box.createVerticalStrut(8));

        // Section 3 : Authentification
        formulaires.add(creerSectionAuthentification());
        formulaires.add(Box.createVerticalStrut(8));

        // Section 4 : Déplacer un robot
        formulaires.add(creerSectionDeplacement());
        formulaires.add(Box.createVerticalStrut(8));

        // Section 5 : Recharger un robot
        formulaires.add(creerSectionRecharge());

        JScrollPane scroll = new JScrollPane(formulaires);
        scroll.setBackground(FOND_PRINCIPAL);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(FOND_PRINCIPAL);
        conteneur.add(scroll, BorderLayout.CENTER);

        return conteneur;
    }

    private JPanel creerSectionDemarrage() {
        JPanel section = creerSection("Démarrer / Arrêter un robot");

        comboRobots = new JComboBox<>();
        styleCombo(comboRobots);
        mettreAJourComboRobots();

        JButton btnDemarrer = creerBouton("Démarrer", VERT_OK);
        JButton btnArreter  = creerBouton("Arrêter", ROUGE_URGENCE);

        btnDemarrer.addActionListener(e -> actionDemarrerRobot());
        btnArreter.addActionListener(e -> actionArreterRobot());

        JPanel boutons = new JPanel(new GridLayout(1, 2, 6, 0));
        boutons.setBackground(FOND_PANNEAU);
        boutons.add(btnDemarrer);
        boutons.add(btnArreter);

        section.add(creerLigne("Robot :", comboRobots));
        section.add(Box.createVerticalStrut(6));
        section.add(boutons);
        return section;
    }

    private JPanel creerSectionMission() {
        JPanel section = creerSection("Affecter une mission de désinfection");

        champZone = creerChamp("ex : Chambre 12, Pharmacie...");
        comboCriticite = new JComboBox<>(NiveauCriticite.values());
        styleCombo(comboCriticite);

        JButton btnMission = creerBouton("Lancer la désinfection", ACCENT_BLEU);
        btnMission.addActionListener(e -> actionLancerMission());

        section.add(creerLigne("Zone :", champZone));
        section.add(Box.createVerticalStrut(6));
        section.add(creerLigne("Criticité :", comboCriticite));
        section.add(Box.createVerticalStrut(8));
        section.add(btnMission);
        return section;
    }

    private JPanel creerSectionAuthentification() {
        JPanel section = creerSection("Authentification (zones sécurisées)");

        champCodeAcces = new JPasswordField();
        champCodeAcces.setEchoChar('●'); // Masquer le code
        // En réalité on utilise un vrai JPasswordField :
        champCodeAcces = new JPasswordField(); // reset pour placer JPasswordField
        JPasswordField pwdField = new JPasswordField();
        pwdField.setBackground(new Color(30, 45, 70));
        pwdField.setForeground(TEXTE_CLAIR);
        pwdField.setCaretColor(TEXTE_CLAIR);
        pwdField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE),
                new EmptyBorder(4, 8, 4, 8)));

        JButton btnAuth = creerBouton("S'authentifier", ORANGE_WARN);
        btnAuth.addActionListener(e -> {
            String code = new String(pwdField.getPassword());
            actionAuthentifier(code);
            pwdField.setText("");
        });

        section.add(creerLigne("Code accès :", pwdField));
        section.add(Box.createVerticalStrut(8));
        section.add(btnAuth);
        return section;
    }

    private JPanel creerSectionDeplacement() {
        JPanel section = creerSection("Déplacer un robot");

        champDestX = creerChamp("X (0-200)");
        champDestY = creerChamp("Y (0-150)");

        JButton btnDeplacer = creerBouton("Déplacer", ACCENT_BLEU);
        btnDeplacer.addActionListener(e -> actionDeplacerRobot());

        JPanel coords = new JPanel(new GridLayout(1, 2, 6, 0));
        coords.setBackground(FOND_PANNEAU);
        coords.add(champDestX);
        coords.add(champDestY);

        section.add(creerLigne("Destination :", coords));
        section.add(Box.createVerticalStrut(8));
        section.add(btnDeplacer);
        return section;
    }

    private JPanel creerSectionRecharge() {
        JPanel section = creerSection("Recharger un robot");
        JButton btnRecharger = creerBouton("Recharger (+30%)", VERT_OK);
        btnRecharger.addActionListener(e -> actionRechargerRobot());
        section.add(btnRecharger);
        return section;
    }

    // CONSOLE DE MONITORING

    private JPanel creerConsoleMonitoring() {
        JPanel conteneur = new JPanel(new BorderLayout(6, 0));
        conteneur.setBackground(FOND_PRINCIPAL);
        conteneur.setBorder(new EmptyBorder(4, 8, 8, 8));
        conteneur.setPreferredSize(new Dimension(0, 180));

        JLabel titre = new JLabel("CONSOLE DE MONITORING");
        titre.setFont(new Font("Arial", Font.BOLD, 12));
        titre.setForeground(TEXTE_CLAIR);
        conteneur.add(titre, BorderLayout.NORTH);

        consoleLog = new JTextArea();
        consoleLog.setBackground(new Color(5, 10, 20));
        consoleLog.setForeground(new Color(100, 220, 100)); // Vert terminal
        consoleLog.setFont(new Font("Monospaced", Font.PLAIN, 11));
        consoleLog.setEditable(false);
        consoleLog.setLineWrap(true);
        consoleLog.setBorder(new EmptyBorder(6, 10, 6, 10));

        JScrollPane scroll = new JScrollPane(consoleLog);
        scroll.setBorder(BorderFactory.createLineBorder(BORDURE));
        scroll.setBackground(new Color(5, 10, 20));
        conteneur.add(scroll, BorderLayout.CENTER);

        // Bouton effacer les logs
        JButton btnEffacer = creerBouton("Effacer", FOND_PANNEAU);
        btnEffacer.setPreferredSize(new Dimension(80, 28));
        btnEffacer.addActionListener(e -> consoleLog.setText(""));
        JPanel barreOutils = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        barreOutils.setBackground(FOND_PRINCIPAL);
        barreOutils.add(btnEffacer);
        conteneur.add(barreOutils, BorderLayout.SOUTH);

        return conteneur;
    }

    // ACTIONS (Boutons)

    private void actionDemarrerRobot() {
        RobotDesinfection rd = getRobotSelectionne();
        if (rd == null) return;
        try {
            rd.demarrer();
            log("Robot " + rd.getId() + " démarré.");
            rafraichirCarteEtCards();
        } catch (RobotException e) {
            log("X " + e.getMessage());
            afficherErreur(e.getMessage());
        }
    }

    private void actionArreterRobot() {
        RobotDesinfection rd = getRobotSelectionne();
        if (rd == null) return;
        rd.arreter();
        log("Robot " + rd.getId() + " arrêté.");
        rafraichirCarteEtCards();
    }

    private void actionLancerMission() {
        String zone = champZone.getText().trim();
        if (zone.isEmpty()) {
            afficherErreur("Veuillez saisir une zone cible.");
            return;
        }

        NiveauCriticite niveau = (NiveauCriticite) comboCriticite.getSelectedItem();

        // Sélection automatique du meilleur robot
        RobotDesinfection rd = gestionnaire.selectionnerRobot(niveau);
        if (rd == null) {
            log("Aucun robot disponible pour le niveau : " + niveau.getLibelle());
            afficherErreur("Aucun robot disponible pour ce niveau de criticité.\n"
                    + "Vérifiez que les robots sont démarrés et ont assez d'énergie.");
            return;
        }

        try {
            rd.desinfecter(zone, niveau);
            log("[" + niveau.getLibelle() + "] Désinfection de « " + zone
                    + " » par " + rd.getId() + " terminée.");
            champZone.setText("");
            rafraichirCarteEtCards();
        } catch (AuthenticationException e) {
            log("Zone sécurisée - Authentification requise : " + e.getMessage());
            afficherErreur("Zone sécurisée !\n" + e.getMessage()
                    + "\nVeuillez vous authentifier d'abord.");
        } catch (RobotException e) {
            log("X Échec de la mission : " + e.getMessage());
            afficherErreur(e.getMessage());
        }
    }

    private void actionAuthentifier(String code) {
        RobotDesinfection rd = getRobotSelectionne();
        if (rd == null) return;
        try {
            rd.authentifier(code);
            log("Robot " + rd.getId() + " authentifié avec succès.");
            afficherInfo("Authentification réussie pour " + rd.getId() + " !");
        } catch (AuthenticationException e) {
            log(" - " + e.getMessage());
            afficherErreur(e.getMessage());
        }
    }

    private void actionDeplacerRobot() {
        RobotDesinfection rd = getRobotSelectionne();
        if (rd == null) return;
        try {
            int destX = Integer.parseInt(champDestX.getText().trim());
            int destY = Integer.parseInt(champDestY.getText().trim());
            rd.deplacer(destX, destY);
            log("Robot " + rd.getId() + " déplacé en (" + destX + "," + destY + ").");
            rafraichirCarteEtCards();
        } catch (NumberFormatException e) {
            afficherErreur("Coordonnées invalides. Entrez des nombres entiers.");
        } catch (RobotException e) {
            log("X Déplacement impossible : " + e.getMessage());
            afficherErreur(e.getMessage());
        }
    }

    private void actionRechargerRobot() {
        RobotDesinfection rd = getRobotSelectionne();
        if (rd == null) return;
        rd.recharger(30);
        log("Robot " + rd.getId() + " rechargé de 30%. Énergie : " + rd.getEnergie() + "%");
        rafraichirCarteEtCards();
    }

    private void declencherAlerteGenerale() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Déclencher l'alerte générale ?\nTous les robots en tâche secondaire seront arrêtés.",
                "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            gestionnaire.alerteGenerale();
            labelStatutAlerte.setText("ALERTE GÉNÉRALE ACTIVE");
            labelStatutAlerte.setForeground(ROUGE_URGENCE);
            log("ALERTE GÉNÉRALE DÉCLENCHÉE !");
            rafraichirCarteEtCards();
        }
    }

    // HELPERS

    /** Récupère le robot RobotDesinfection sélectionné dans le combo */
    private RobotDesinfection getRobotSelectionne() {
        String idSelectionne = (String) comboRobots.getSelectedItem();
        if (idSelectionne == null) {
            afficherErreur("Aucun robot sélectionné.");
            return null;
        }
        for (RobotDesinfection rd : gestionnaire.getRobotsDesinfection()) {
            if (rd.getId().equals(idSelectionne)) return rd;
        }
        return null;
    }

    /** Met à jour le combo de sélection des robots */
    private void mettreAJourComboRobots() {
        if (comboRobots == null) return;
        String selection = (String) comboRobots.getSelectedItem();
        comboRobots.removeAllItems();
        for (RobotDesinfection rd : gestionnaire.getRobotsDesinfection()) {
            comboRobots.addItem(rd.getId());
        }
        if (selection != null) comboRobots.setSelectedItem(selection);
    }

    /** Ajoute une ligne horodatée dans la console */
    public void log(String message) {
        SwingUtilities.invokeLater(() -> {
            consoleLog.append("> " + message + "\n");
            consoleLog.setCaretPosition(consoleLog.getDocument().getLength());
        });
    }

    /** Démarre un timer pour rafraîchir l'interface toutes les 2 secondes */
    private void demarrerRefreshAuto() {
        timerRefresh = new Timer(2000, e -> rafraichirCarteEtCards());
        timerRefresh.start();
    }

    // CONSTRUCTEURS DE COMPOSANTS

    private JPanel creerSection(String titre) {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBackground(FOND_PANNEAU);
        section.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE, 1),
                new EmptyBorder(10, 12, 10, 12)
        ));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitre = new JLabel(titre);
        lblTitre.setFont(new Font("Arial", Font.BOLD, 12));
        lblTitre.setForeground(ACCENT_BLEU);
        lblTitre.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblTitre.setBorder(new EmptyBorder(0, 0, 8, 0));
        section.add(lblTitre);

        return section;
    }

    private JPanel creerLigne(String labelText, JComponent composant) {
        JPanel ligne = new JPanel(new BorderLayout(8, 0));
        ligne.setBackground(FOND_PANNEAU);
        ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        ligne.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.PLAIN, 11));
        label.setForeground(TEXTE_GRIS);
        label.setPreferredSize(new Dimension(75, 28));
        ligne.add(label, BorderLayout.WEST);
        ligne.add(composant, BorderLayout.CENTER);
        return ligne;
    }

    private JTextField creerChamp(String placeholder) {
        JTextField champ = new JTextField();
        champ.setBackground(new Color(30, 45, 70));
        champ.setForeground(TEXTE_CLAIR);
        champ.setCaretColor(TEXTE_CLAIR);
        champ.setFont(new Font("Arial", Font.PLAIN, 11));
        champ.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE),
                new EmptyBorder(4, 8, 4, 8)));
        champ.setToolTipText(placeholder);
        return champ;
    }

    private <T> void styleCombo(JComboBox<T> combo) {
        combo.setBackground(new Color(30, 45, 70));
        combo.setForeground(Color.BLACK);
        combo.setFont(new Font("Arial", Font.PLAIN, 11));
        combo.setBorder(BorderFactory.createLineBorder(BORDURE));
    }

    private JButton creerBouton(String texte, Color couleur) {
        JButton btn = new JButton(texte);
        btn.setBackground(couleur);
        btn.setForeground(ACCENT_BLEU);
        btn.setFont(new Font("Arial", Font.BOLD, 11));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        // Effet hover
        Color hoverColor = couleur.brighter();
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hoverColor); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(couleur); }
        });
        return btn;
    }

    private void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur",
                JOptionPane.ERROR_MESSAGE);
    }

    private void afficherInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // POINT D'ENTRÉE

    /**
     * Point d'entrée principal de l'application.
     * Crée la flotte et lance l'interface graphique.
     */
    public static void main(String[] args) {
        // Thème natif du système
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            // Création de la flotte hospitalière
            GestionnaireHospitalier gestionnaire =
                    new GestionnaireHospitalier("Hôpital Charles Nicolle");

            // Robot 1 : désinfection générale
            RobotDesinfection r1 = new RobotDesinfection("DESIN-01", 20, 30, "admin1234");
            // Robot 2 : bloc opératoire et zones critiques
            RobotDesinfection r2 = new RobotDesinfection("DESIN-02", 80, 50, "bloc5678");
            // Robot 3 : couloirs et chambres
            RobotDesinfection r3 = new RobotDesinfection("DESIN-03", 50, 100, "nurse9012");

            gestionnaire.ajouterRobot(r1);
            gestionnaire.ajouterRobot(r2);
            gestionnaire.ajouterRobot(r3);

            // Démarrage automatique des robots pour la démo
            try {
                r1.demarrer();
                r2.demarrer();
                r3.demarrer();
            } catch (RobotException e) {
                System.err.println("Erreur de démarrage : " + e.getMessage());
            }

            // Lancement de l'interface
            StationControle station = new StationControle(gestionnaire);
            station.setVisible(true);

            // Log initial de démonstration
            station.log("Flotte initialisée : 3 robots de désinfection");
            station.log("Codes d'accès : DESIN-01=admin1234 | DESIN-02=bloc5678 | DESIN-03=nurse9012");
            station.log("Les zones 'pharmacie', 'bloc opératoire', 'laboratoire' nécessitent une auth.");
        });
    }
}
