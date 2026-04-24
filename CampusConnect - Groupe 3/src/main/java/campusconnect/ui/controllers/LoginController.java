package campusconnect.ui.controllers;

import campusconnect.auth.Session;
import campusconnect.dao.UtilisateurDAO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Écran de connexion — première vue affichée au lancement.
 * Fond bleu marine, carte blanche centrée.
 */
public class LoginController {

    private Stage stage;
    private TextField loginField;
    private PasswordField mdpField;
    private Label errorLabel;

    public void show(Stage stage) {
        this.stage = stage;

        // ── Carte de login ─────────────────────────────────────────────────
        VBox card = new VBox(16);
        card.getStyleClass().add("login-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(420);

        // Logo
        Text logo = new Text("🎓");
        logo.getStyleClass().add("login-logo");

        // Titre
        Label title = new Label("CampusConnect");
        title.getStyleClass().add("login-title");

        Label subtitle = new Label("Connectez-vous a votre espace");
        subtitle.getStyleClass().add("login-subtitle");

        // Séparateur
        Region sep = new Region();
        sep.setPrefHeight(8);

        // Champ login
        Label loginLbl = new Label("IDENTIFIANT");
        loginLbl.getStyleClass().add("field-label");
        loginField = new TextField();
        loginField.setPromptText("Votre identifiant");
        loginField.setPrefHeight(42);

        // Champ mot de passe
        Label mdpLbl = new Label("MOT DE PASSE");
        mdpLbl.getStyleClass().add("field-label");
        mdpField = new PasswordField();
        mdpField.setPromptText("••••••••");
        mdpField.setPrefHeight(42);

        // Label erreur
        errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setVisible(false);

        // Bouton connexion
        Button btnLogin = new Button("Se connecter");
        btnLogin.getStyleClass().add("btn-primary");
        btnLogin.setPrefWidth(Double.MAX_VALUE);
        btnLogin.setPrefHeight(44);
        btnLogin.setDefaultButton(true);
        btnLogin.setOnAction(e -> tenterConnexion());

        // Note info
        Label infoNote = new Label("Compte admin par defaut : admin / admin123");
        infoNote.setStyle("-fx-font-size:10px; -fx-text-fill:#94A3B8;");

        card.getChildren().addAll(
            logo, title, subtitle, sep,
            loginLbl, loginField,
            mdpLbl, mdpField,
            errorLabel,
            btnLogin,
            infoNote
        );

        // ── Layout centré sur fond sombre ──────────────────────────────────
        StackPane root = new StackPane(card);
        root.getStyleClass().add("login-root");
        root.setPadding(new Insets(40));

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(
            getClass().getResource("/css/app.css").toExternalForm());

        stage.setTitle("CampusConnect — Connexion");
        stage.setScene(scene);
        stage.setMinWidth(500);
        stage.setMinHeight(500);
        stage.centerOnScreen();
        stage.show();

        loginField.requestFocus();
    }

    private void tenterConnexion() {
        String login = loginField.getText().trim();
        String mdp   = mdpField.getText();

        if (login.isEmpty() || mdp.isEmpty()) {
            afficherErreur("Veuillez remplir tous les champs.");
            return;
        }

        try {
            UtilisateurDAO dao = new UtilisateurDAO();
            boolean ok = dao.authentifier(login, mdp);

            if (ok) {
                // Redirection vers la fenêtre principale
                new MainController().show(stage);
            } else {
                afficherErreur("Identifiant ou mot de passe incorrect.");
                mdpField.clear();
            }
        } catch (Exception e) {
            afficherErreur("Erreur de connexion : " + e.getMessage());
        }
    }

    private void afficherErreur(String msg) {
        errorLabel.setText("⚠  " + msg);
        errorLabel.setVisible(true);
    }
}
