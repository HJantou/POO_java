package campusconnect.ui.controllers;

import campusconnect.auth.Role;
import campusconnect.auth.Session;
import campusconnect.ui.panels.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Fenêtre principale après authentification.
 * Sidebar de navigation + zone de contenu dynamique.
 * Les onglets affichés dépendent du rôle connecté.
 */
public class MainController {

    private Stage stage;
    private VBox contentArea;
    private Button activeBtn;
    private Label topbarTitle;

    public void show(Stage stage) {
        this.stage = stage;

        // ── Sidebar ────────────────────────────────────────────────────────
        VBox sidebar = buildSidebar();

        // ── Zone de contenu ────────────────────────────────────────────────
        contentArea = new VBox();
        contentArea.getStyleClass().add("content-area");
        contentArea.setFillWidth(true);
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(contentArea);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        // ── Topbar ─────────────────────────────────────────────────────────
        HBox topbar = buildTopbar();

        // ── Layout principal ───────────────────────────────────────────────
        VBox mainRight = new VBox(topbar, scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        HBox root = new HBox(sidebar, mainRight);
        HBox.setHgrow(mainRight, Priority.ALWAYS);

        Scene scene = new Scene(root, 1200, 720);
        scene.getStylesheets().add(
            getClass().getResource("/css/app.css").toExternalForm());

        stage.setTitle("CampusConnect");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.centerOnScreen();

        // Afficher la page d'accueil
        afficherDashboard();
    }

    // ── Sidebar ────────────────────────────────────────────────────────────────
    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar");

        // Logo
        Label logo = new Label("CampusConnect");
        logo.getStyleClass().add("sidebar-logo");
        Label sub = new Label("Gestion Universitaire");
        sub.getStyleClass().add("sidebar-subtitle");
        sidebar.getChildren().addAll(logo, sub);

        // Navigation selon le rôle
        Role role = Session.getRole();

        if (role == Role.ADMINISTRATEUR) {
            addNavSection(sidebar, "ADMINISTRATION");
            addNavBtn(sidebar, "🏠  Tableau de bord",   () -> afficher(new DashboardPanel(),   "Tableau de bord"));
            addNavBtn(sidebar, "👩‍🎓  Etudiants",          () -> afficher(new EtudiantsPanel(),   "Etudiants"));
            addNavBtn(sidebar, "👨‍🏫  Enseignants",         () -> afficher(new EnseignantsPanel(), "Enseignants"));
            addNavBtn(sidebar, "📚  Cours & Groupes",     () -> afficher(new CoursPanel(),       "Cours & Groupes"));
            addNavBtn(sidebar, "🏫  Salles",              () -> afficher(new SallesPanel(),      "Salles"));
            addNavSection(sidebar, "PLANNING");
            addNavBtn(sidebar, "📅  Planifier seances",   () -> afficher(new SeancesPanel(),     "Planification"));
            addNavSection(sidebar, "PEDAGOGIE");
            addNavBtn(sidebar, "📝  Inscriptions",        () -> afficher(new InscriptionsPanel(),"Inscriptions"));
            addNavBtn(sidebar, "⭐  Notes",               () -> afficher(new NotesPanel(),       "Notes"));

        } else if (role == Role.ENSEIGNANT) {
            addNavSection(sidebar, "MON ESPACE");
            addNavBtn(sidebar, "🏠  Tableau de bord",    () -> afficher(new DashboardPanel(),    "Tableau de bord"));
            addNavBtn(sidebar, "👥  Mes groupes",         () -> afficher(new MesGroupesPanel(),   "Mes groupes"));
            addNavBtn(sidebar, "📅  Mon planning",        () -> afficher(new MonPlanningPanel(),  "Mon planning"));
            addNavSection(sidebar, "PEDAGOGIE");
            addNavBtn(sidebar, "⭐  Saisir les notes",    () -> afficher(new NotesPanel(),        "Notes"));
            addNavBtn(sidebar, "📋  Releves de notes",    () -> afficher(new RelevesPanel(),      "Releves"));

        } else if (role == Role.ETUDIANT) {
            addNavSection(sidebar, "MON ESPACE");
            addNavBtn(sidebar, "🏠  Tableau de bord",    () -> afficher(new DashboardPanel(),    "Tableau de bord"));
            addNavBtn(sidebar, "📋  Mes notes",           () -> afficher(new MesNotesPanel(),     "Mes notes"));
            addNavBtn(sidebar, "📄  Mon releve",          () -> afficher(new MonRelevePanel(),    "Mon releve"));
            addNavBtn(sidebar, "📅  Mon planning",        () -> afficher(new MonPlanningPanel(),  "Mon planning"));
        }

        // ── Section COMPTE — visible pour tous les rôles ───────────────────
        addNavSection(sidebar, "MON COMPTE");
        addNavBtn(sidebar, "⚙  Gerer mon compte",
            () -> afficher(new MonComptePanel(), "Mon Compte"));

        // Spacer + déconnexion
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnLogout = new Button("⬅  Se deconnecter");
        btnLogout.getStyleClass().add("nav-btn");
        btnLogout.setStyle("-fx-text-fill: #EF4444;");
        btnLogout.setOnAction(e -> seDeconnecter());

        sidebar.getChildren().addAll(spacer, btnLogout);
        return sidebar;
    }

    private void addNavSection(VBox sidebar, String title) {
        Label lbl = new Label(title);
        lbl.getStyleClass().add("nav-section-label");
        sidebar.getChildren().add(lbl);
    }

    private void addNavBtn(VBox sidebar, String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-btn");
        btn.setOnAction(e -> {
            setActiveBtn(btn);
            action.run();
        });
        sidebar.getChildren().add(btn);
    }

    private void setActiveBtn(Button btn) {
        if (activeBtn != null) activeBtn.getStyleClass().remove("nav-btn-active");
        activeBtn = btn;
        btn.getStyleClass().add("nav-btn-active");
    }

    // ── Topbar ─────────────────────────────────────────────────────────────────
    private HBox buildTopbar() {
        HBox topbar = new HBox();
        topbar.getStyleClass().add("topbar");
        topbar.setAlignment(Pos.CENTER_LEFT);

        topbarTitle = new Label("Tableau de bord");
        topbarTitle.getStyleClass().add("topbar-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        String badgeStyle = switch (Session.getRole()) {
            case ADMINISTRATEUR -> "badge-admin";
            case ENSEIGNANT     -> "badge-enseignant";
            case ETUDIANT       -> "badge-etudiant";
        };
        String roleText = switch (Session.getRole()) {
            case ADMINISTRATEUR -> "Administrateur";
            case ENSEIGNANT     -> "Enseignant";
            case ETUDIANT       -> "Etudiant";
        };

        Label badge = new Label(roleText);
        badge.getStyleClass().add(badgeStyle);

        // Bouton compte cliquable dans la topbar
        Button btnCompte = new Button("👤  " + Session.getNomComplet());
        btnCompte.getStyleClass().add("user-badge");
        btnCompte.setStyle("-fx-cursor: hand;");
        btnCompte.setOnAction(e -> afficher(new MonComptePanel(), "Mon Compte"));

        topbar.getChildren().addAll(topbarTitle, spacer, badge, btnCompte);
        topbar.setPadding(new Insets(12, 24, 12, 24));
        return topbar;
    }

    // ── Navigation ─────────────────────────────────────────────────────────────
    private void afficher(javafx.scene.Node panel, String titre) {
        contentArea.getChildren().setAll(panel);
        if (topbarTitle != null) topbarTitle.setText(titre);
    }

    private void afficherDashboard() {
        afficher(new DashboardPanel(), "Tableau de bord");
    }

    private void seDeconnecter() {
        Session.fermer();
        new LoginController().show(stage);
    }
}