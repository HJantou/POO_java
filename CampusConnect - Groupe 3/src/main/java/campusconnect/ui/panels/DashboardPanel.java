package campusconnect.ui.panels;

import campusconnect.auth.Session;
import campusconnect.dao.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

/** Tableau de bord affiché à la connexion — statistiques selon le rôle. */
public class DashboardPanel extends VBox {

    public DashboardPanel() {
        setSpacing(24);
        setPadding(new Insets(8, 0, 0, 0));

        // En-tête
        Label title = new Label("Bonjour, " + Session.getNomComplet() + " 👋");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Voici un apercu de votre espace CampusConnect");
        subtitle.getStyleClass().add("page-subtitle");

        getChildren().addAll(title, subtitle);

        try {
            switch (Session.getRole()) {
                case ADMINISTRATEUR -> buildAdminDashboard();
                case ENSEIGNANT     -> buildEnseignantDashboard();
                case ETUDIANT       -> buildEtudiantDashboard();
            }
        } catch (Exception e) {
            getChildren().add(new Label("Erreur chargement : " + e.getMessage()));
        }
    }

    private void buildAdminDashboard() throws Exception {
        int nbEtu = new EtudiantDAO().lireTous().size();
        int nbEns = new EnseignantDAO().lireTous().size();
        int nbCours = new CoursDAO().lireTous().size();
        int nbGroupes = new GroupeDAO().lireTous().size();
        int nbSalles = new SalleDAO().lireTous().size();
        int nbSeances = new SeanceDAO().lireTous().size();

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
            statCard("👩‍🎓", String.valueOf(nbEtu),   "Etudiants",   "#DBEAFE"),
            statCard("👨‍🏫", String.valueOf(nbEns),   "Enseignants", "#D1FAE5"),
            statCard("📚", String.valueOf(nbCours),  "Cours",       "#EDE9FE"),
            statCard("👥", String.valueOf(nbGroupes),"Groupes",     "#FEF3C7"),
            statCard("🏫", String.valueOf(nbSalles), "Salles",      "#FCE7F3"),
            statCard("📅", String.valueOf(nbSeances),"Seances",     "#CCFBF1")
        );

        Label secTitle = new Label("Acces rapides");
        secTitle.getStyleClass().add("card-title");

        getChildren().addAll(stats, buildInfoCard(
            "ℹ  Compte administrateur actif",
            "Vous avez acces a toutes les fonctionnalites de gestion. "
            + "Utilisez la barre de navigation pour gerer etudiants, enseignants, cours, salles et seances.",
            "#EEF2FF"
        ));
    }

    private void buildEnseignantDashboard() throws Exception {
        EnseignantDAO.EnseignantRecord ens =
            new EnseignantDAO().lireParUtilisateur(Session.getId());
        if (ens == null) { getChildren().add(new Label("Profil enseignant introuvable.")); return; }

        int nbGroupes = new GroupeDAO().lireParEnseignant(ens.id()).size();
        int nbSeances = new SeanceDAO().lireParEnseignant(ens.id()).size();

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
            statCard("👥", String.valueOf(nbGroupes), "Mes groupes", "#DBEAFE"),
            statCard("📅", String.valueOf(nbSeances), "Mes seances", "#D1FAE5")
        );

        getChildren().addAll(stats, buildInfoCard(
            "📚  " + ens.departement() + "  —  " + ens.statut(),
            "Utilisez la navigation pour consulter vos groupes, votre planning "
            + "et saisir les notes de vos etudiants.",
            "#EEF2FF"
        ));
    }

    private void buildEtudiantDashboard() throws Exception {
        EtudiantDAO.EtudiantRecord etu =
            new EtudiantDAO().lireParUtilisateur(Session.getId());
        if (etu == null) { getChildren().add(new Label("Profil etudiant introuvable.")); return; }

        var inscriptions = new InscriptionDAO().lireParEtudiant(etu.id());

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
            statCard("🎓", etu.matricule(),            "Matricule",       "#DBEAFE"),
            statCard("📚", String.valueOf(etu.anneeEtude()) + "e annee",
                                                       "Annee",           "#D1FAE5"),
            statCard("🏫", etu.filiere(),              "Filiere",         "#EDE9FE"),
            statCard("📋", String.valueOf(inscriptions.size()), "Inscriptions", "#FEF3C7")
        );

        getChildren().addAll(stats, buildInfoCard(
            "Bienvenue " + etu.getNomComplet(),
            "Consultez vos notes, votre releve de notes et votre planning de cours "
            + "depuis le menu de navigation.",
            "#EEF2FF"
        ));
    }

    // ── Helpers UI ─────────────────────────────────────────────────────────────
    private VBox statCard(String emoji, String value, String label, String bg) {
        VBox card = new VBox(4);
        card.getStyleClass().add("stat-card");
        card.setStyle("-fx-background-color: " + bg + ";");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMinWidth(150);

        Text emj = new Text(emoji);
        emj.setStyle("-fx-font-size:22px;");
        Label val = new Label(value);
        val.getStyleClass().add("stat-number");
        Label lbl = new Label(label);
        lbl.getStyleClass().add("stat-label");

        card.getChildren().addAll(emj, val, lbl);
        return card;
    }

    private VBox buildInfoCard(String titre, String corps, String bg) {
        VBox card = new VBox(8);
        card.getStyleClass().add("card");
        card.setStyle("-fx-background-color:" + bg + ";");

        Label t = new Label(titre);
        t.getStyleClass().add("card-title");
        Label c = new Label(corps);
        c.setWrapText(true);
        c.setStyle("-fx-text-fill: #475569; -fx-font-size:12px;");

        card.getChildren().addAll(t, c);
        return card;
    }
}
