package campusconnect.ui.panels;

import campusconnect.auth.Session;
import campusconnect.auth.HashUtil;
import campusconnect.dao.DatabaseManager;
import campusconnect.dao.EtudiantDAO;
import campusconnect.dao.EnseignantDAO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Panel "Mon Compte" — accessible à tous les rôles.
 * Permet :
 *  - Voir ses informations personnelles
 *  - Modifier nom, prénom, email
 *  - Changer son mot de passe (avec vérification de l'ancien)
 */
public class MonComptePanel extends VBox {

    private TextField tfNom;
    private TextField tfPrenom;
    private TextField tfEmail;
    private Label     lblLogin;
    private Label     lblRole;
    private Label     msgInfos;
    private Label     msgMdp;

    public MonComptePanel() {
        setSpacing(24);
        setPadding(new Insets(8, 0, 0, 0));
        buildUI();
    }

    private void buildUI() {
        // ── En-tête ────────────────────────────────────────────────────────
        Label title = new Label("👤  Mon Compte");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Modifier vos informations personnelles et votre mot de passe");
        subtitle.getStyleClass().add("page-subtitle");
        getChildren().addAll(title, subtitle);

        // ── Carte : Informations du profil ─────────────────────────────────
        VBox cardInfos = new VBox(16);
        cardInfos.getStyleClass().add("card");
        cardInfos.setMaxWidth(600);

        Label titreInfos = new Label("Informations personnelles");
        titreInfos.getStyleClass().add("card-title");

        // Champs non modifiables
        GridPane gridLecture = new GridPane();
        gridLecture.setHgap(16); gridLecture.setVgap(10);

        lblLogin = new Label(Session.getLogin());
        lblLogin.setStyle("-fx-font-weight:bold; -fx-text-fill:#1B3A5C;");
        lblRole = new Label(Session.getRole().name());
        lblRole.getStyleClass().add(badgeStyle());

        gridLecture.addRow(0, fieldLabel("Identifiant (login)"), lblLogin);
        gridLecture.addRow(1, fieldLabel("Rôle"),                lblRole);

        // Séparateur
        Separator sep1 = new Separator();

        // Champs modifiables
        GridPane gridEdit = new GridPane();
        gridEdit.setHgap(16); gridEdit.setVgap(12);

        tfNom    = new TextField(Session.getNom());
        tfPrenom = new TextField(Session.getPrenom());
        tfEmail  = new TextField(chargerEmail());

        tfNom.setPrefWidth(280);
        tfPrenom.setPrefWidth(280);
        tfEmail.setPrefWidth(280);

        gridEdit.addRow(0, fieldLabel("Nom"),    tfNom);
        gridEdit.addRow(1, fieldLabel("Prénom"), tfPrenom);
        gridEdit.addRow(2, fieldLabel("Email"),  tfEmail);

        // Message retour
        msgInfos = new Label();
        msgInfos.setStyle("-fx-font-size:12px;");
        msgInfos.setVisible(false);

        // Bouton sauvegarder
        Button btnSave = new Button("💾  Enregistrer les modifications");
        btnSave.getStyleClass().add("btn-primary");
        btnSave.setOnAction(e -> sauvegarderInfos());

        cardInfos.getChildren().addAll(
            titreInfos, gridLecture, sep1, gridEdit, msgInfos, btnSave
        );

        // ── Carte : Changement de mot de passe ─────────────────────────────
        VBox cardMdp = new VBox(16);
        cardMdp.getStyleClass().add("card");
        cardMdp.setMaxWidth(600);

        Label titreMdp = new Label("Changer le mot de passe");
        titreMdp.getStyleClass().add("card-title");

        Label infoConso = new Label(
            "ℹ  Saisissez votre mot de passe actuel pour confirmer votre identité.");
        infoConso.setStyle("-fx-text-fill:#64748B; -fx-font-size:11px;");
        infoConso.setWrapText(true);

        GridPane gridMdp = new GridPane();
        gridMdp.setHgap(16); gridMdp.setVgap(12);

        PasswordField pfActuel   = new PasswordField();
        PasswordField pfNouveau  = new PasswordField();
        PasswordField pfConfirm  = new PasswordField();

        pfActuel.setPromptText("Mot de passe actuel");
        pfNouveau.setPromptText("Nouveau mot de passe (min. 6 caractères)");
        pfConfirm.setPromptText("Confirmer le nouveau mot de passe");

        pfActuel.setPrefWidth(280);
        pfNouveau.setPrefWidth(280);
        pfConfirm.setPrefWidth(280);

        // Indicateur de force du mot de passe
        ProgressBar pbForce = new ProgressBar(0);
        pbForce.setPrefWidth(280);
        pbForce.setStyle("-fx-accent: #DC2626;");
        Label lblForce = new Label("Force : —");
        lblForce.setStyle("-fx-font-size:11px; -fx-text-fill:#64748B;");

        pfNouveau.textProperty().addListener((obs, old, val) -> {
            double force = calculerForce(val);
            pbForce.setProgress(force);
            if (force < 0.34) {
                pbForce.setStyle("-fx-accent: #DC2626;");
                lblForce.setText("Force : Faible");
            } else if (force < 0.67) {
                pbForce.setStyle("-fx-accent: #D97706;");
                lblForce.setText("Force : Moyenne");
            } else {
                pbForce.setStyle("-fx-accent: #16A34A;");
                lblForce.setText("Force : Forte");
            }
        });

        gridMdp.addRow(0, fieldLabel("Mot de passe actuel"),    pfActuel);
        gridMdp.addRow(1, fieldLabel("Nouveau mot de passe"),   pfNouveau);
        gridMdp.addRow(2, fieldLabel("Confirmer"),              pfConfirm);
        gridMdp.addRow(3, fieldLabel("Force"),
            new HBox(8, pbForce, lblForce) {{ setAlignment(Pos.CENTER_LEFT); }});

        msgMdp = new Label();
        msgMdp.setStyle("-fx-font-size:12px;");
        msgMdp.setVisible(false);

        Button btnMdp = new Button("🔒  Changer le mot de passe");
        btnMdp.getStyleClass().add("btn-primary");
        btnMdp.setOnAction(e ->
            changerMotDePasse(pfActuel, pfNouveau, pfConfirm));

        // Lien "Mot de passe oublié"
        Label lienOubli = new Label("Mot de passe oublié ? Contactez l'administrateur.");
        lienOubli.setStyle("-fx-text-fill:#2563A8; -fx-font-size:11px;");

        cardMdp.getChildren().addAll(
            titreMdp, infoConso, gridMdp, msgMdp, btnMdp, lienOubli
        );

        // ── Carte info admin (reset mot de passe) ─────────────────────────
        // Visible uniquement pour l'admin
        getChildren().addAll(cardInfos, cardMdp);

        if (Session.estAdmin()) {
            getChildren().add(buildCarteAdminReset());
        }
    }

    // ── Réinitialisation admin ─────────────────────────────────────────────
    private VBox buildCarteAdminReset() {
        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        card.setMaxWidth(600);
        card.setStyle("-fx-background-color:#FFF7ED;");

        Label titre = new Label("🔑  Réinitialiser le mot de passe d'un utilisateur");
        titre.getStyleClass().add("card-title");
        titre.setStyle("-fx-text-fill:#92400E;");

        Label info = new Label(
            "En tant qu'administrateur, vous pouvez réinitialiser le mot de passe " +
            "de n'importe quel utilisateur sans connaître l'ancien.");
        info.setWrapText(true);
        info.setStyle("-fx-text-fill:#78350F; -fx-font-size:11px;");

        GridPane g = new GridPane();
        g.setHgap(16); g.setVgap(12);

        TextField    tfLogin    = new TextField();
        PasswordField pfNouveauA = new PasswordField();
        PasswordField pfConfirmA = new PasswordField();
        tfLogin.setPromptText("Login de l'utilisateur");
        pfNouveauA.setPromptText("Nouveau mot de passe");
        pfConfirmA.setPromptText("Confirmer");
        tfLogin.setPrefWidth(280);
        pfNouveauA.setPrefWidth(280);
        pfConfirmA.setPrefWidth(280);

        g.addRow(0, fieldLabel("Login utilisateur"), tfLogin);
        g.addRow(1, fieldLabel("Nouveau mot de passe"), pfNouveauA);
        g.addRow(2, fieldLabel("Confirmer"), pfConfirmA);

        Label msgReset = new Label();
        msgReset.setStyle("-fx-font-size:12px;");
        msgReset.setVisible(false);

        Button btnReset = new Button("🔄  Réinitialiser");
        btnReset.setStyle(
            "-fx-background-color:#D97706; -fx-text-fill:white; " +
            "-fx-font-weight:bold; -fx-background-radius:7; -fx-padding:9 20;");
        btnReset.setOnAction(e -> {
            String login  = tfLogin.getText().trim();
            String mdpN   = pfNouveauA.getText();
            String mdpC   = pfConfirmA.getText();

            if (login.isEmpty() || mdpN.isEmpty()) {
                afficherMsg(msgReset, "Tous les champs sont obligatoires.", false); return;
            }
            if (!mdpN.equals(mdpC)) {
                afficherMsg(msgReset, "Les mots de passe ne correspondent pas.", false); return;
            }
            if (mdpN.length() < 6) {
                afficherMsg(msgReset, "Le mot de passe doit contenir au moins 6 caractères.", false); return;
            }
            try {
                boolean ok = resetMotDePasseAdmin(login, mdpN);
                if (ok) {
                    afficherMsg(msgReset, "✅  Mot de passe de '" + login + "' réinitialisé.", true);
                    tfLogin.clear(); pfNouveauA.clear(); pfConfirmA.clear();
                } else {
                    afficherMsg(msgReset, "Login introuvable : '" + login + "'.", false);
                }
            } catch (Exception ex) {
                afficherMsg(msgReset, "Erreur : " + ex.getMessage(), false);
            }
        });

        card.getChildren().addAll(titre, info, g, msgReset, btnReset);
        return card;
    }

    // ── Logique métier ─────────────────────────────────────────────────────
    private void sauvegarderInfos() {
        String nom    = tfNom.getText().trim();
        String prenom = tfPrenom.getText().trim();
        String email  = tfEmail.getText().trim();

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
            afficherMsg(msgInfos, "Tous les champs sont obligatoires.", false);
            return;
        }
        if (!email.contains("@")) {
            afficherMsg(msgInfos, "Adresse email invalide.", false);
            return;
        }
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            String sql = "UPDATE utilisateurs SET nom=?, prenom=?, email=? WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nom);
                ps.setString(2, prenom);
                ps.setString(3, email);
                ps.setInt(4, Session.getId());
                ps.executeUpdate();
            }
            // Mettre à jour la session en mémoire
            Session.ouvrir(Session.getId(), Session.getLogin(), nom, prenom, Session.getRole());
            afficherMsg(msgInfos, "✅  Informations mises à jour avec succès.", true);
        } catch (Exception ex) {
            afficherMsg(msgInfos, "Erreur : " + ex.getMessage(), false);
        }
    }

    private void changerMotDePasse(PasswordField pfActuel,
                                    PasswordField pfNouveau,
                                    PasswordField pfConfirm) {
        String actuel  = pfActuel.getText();
        String nouveau = pfNouveau.getText();
        String confirm = pfConfirm.getText();

        if (actuel.isEmpty() || nouveau.isEmpty() || confirm.isEmpty()) {
            afficherMsg(msgMdp, "Tous les champs sont obligatoires.", false); return;
        }
        if (!nouveau.equals(confirm)) {
            afficherMsg(msgMdp, "Les nouveaux mots de passe ne correspondent pas.", false); return;
        }
        if (nouveau.length() < 6) {
            afficherMsg(msgMdp, "Le mot de passe doit contenir au moins 6 caractères.", false); return;
        }
        if (nouveau.equals(actuel)) {
            afficherMsg(msgMdp, "Le nouveau mot de passe doit être différent de l'ancien.", false); return;
        }
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();

            // Vérifier l'ancien mot de passe
            String sqlCheck = "SELECT mdp_hash FROM utilisateurs WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
                ps.setInt(1, Session.getId());
                ResultSet rs = ps.executeQuery();
                if (!rs.next() || !HashUtil.verifier(actuel, rs.getString("mdp_hash"))) {
                    afficherMsg(msgMdp, "Mot de passe actuel incorrect.", false);
                    return;
                }
            }

            // Mettre à jour
            String sqlUpdate = "UPDATE utilisateurs SET mdp_hash=? WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setString(1, HashUtil.sha256(nouveau));
                ps.setInt(2, Session.getId());
                ps.executeUpdate();
            }

            afficherMsg(msgMdp, "✅  Mot de passe changé avec succès.", true);
            pfActuel.clear(); pfNouveau.clear(); pfConfirm.clear();
        } catch (Exception ex) {
            afficherMsg(msgMdp, "Erreur : " + ex.getMessage(), false);
        }
    }

    private boolean resetMotDePasseAdmin(String login, String nouveauMdp) throws Exception {
        Connection conn = DatabaseManager.getInstance().getConnection();
        String sql = "UPDATE utilisateurs SET mdp_hash=? WHERE login=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, HashUtil.sha256(nouveauMdp));
            ps.setString(2, login);
            int rows = ps.executeUpdate();
            return rows > 0;
        }
    }

    // ── Helpers ────────────────────────────────────────────────────────────
    private String chargerEmail() {
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            String sql = "SELECT email FROM utilisateurs WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, Session.getId());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getString("email");
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "";
    }

    private double calculerForce(String mdp) {
        if (mdp.length() < 4) return 0.1;
        double score = 0;
        if (mdp.length() >= 6)  score += 0.2;
        if (mdp.length() >= 10) score += 0.2;
        if (mdp.matches(".*[A-Z].*")) score += 0.2;
        if (mdp.matches(".*[0-9].*")) score += 0.2;
        if (mdp.matches(".*[^a-zA-Z0-9].*")) score += 0.2;
        return Math.min(score, 1.0);
    }

    private void afficherMsg(Label lbl, String msg, boolean succes) {
        lbl.setText(msg);
        lbl.setStyle(succes
            ? "-fx-text-fill:#16A34A; -fx-font-size:12px; -fx-font-weight:bold;"
            : "-fx-text-fill:#DC2626; -fx-font-size:12px; -fx-font-weight:bold;");
        lbl.setVisible(true);
    }

    private String badgeStyle() {
        return switch (Session.getRole()) {
            case ADMINISTRATEUR -> "badge-admin";
            case ENSEIGNANT     -> "badge-enseignant";
            case ETUDIANT       -> "badge-etudiant";
        };
    }

    private Label fieldLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("field-label");
        l.setMinWidth(180);
        return l;
    }
}