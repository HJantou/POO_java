package campusconnect.ui.panels;

import campusconnect.auth.Role;
import campusconnect.dao.EtudiantDAO;
import campusconnect.dao.UtilisateurDAO;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

/** Panel CRUD — Etudiants (Administrateur uniquement). */
public class EtudiantsPanel extends VBox {

    private TableView<EtudiantDAO.EtudiantRecord> table;
    private EtudiantDAO dao;

    public EtudiantsPanel() {
        setSpacing(20);

        try {
            dao = new EtudiantDAO();
            buildUI();
            charger();
        } catch (Exception e) {
            getChildren().add(new Label("Erreur : " + e.getMessage()));
        }
    }

    private void buildUI() {
        // En-tête
        Label title   = new Label("👩‍🎓  Gestion des Etudiants");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Ajouter, modifier et supprimer des etudiants");
        subtitle.getStyleClass().add("page-subtitle");

        // Bouton ajout
        Button btnAjouter = new Button("+ Nouvel etudiant");
        btnAjouter.getStyleClass().add("btn-primary");
        btnAjouter.setOnAction(e -> afficherFormulaire(null));

        HBox header = new HBox(12, new VBox(4, title, subtitle));
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(spacer, btnAjouter);
        header.setAlignment(Pos.CENTER_LEFT);

        // Table
        table = new TableView<>();
        table.getStyleClass().add("card");
        table.setPrefHeight(500);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<EtudiantDAO.EtudiantRecord, String> colMat    = col("Matricule",   130);
        TableColumn<EtudiantDAO.EtudiantRecord, String> colNom    = col("Nom Complet", 200);
        TableColumn<EtudiantDAO.EtudiantRecord, String> colFil    = col("Filiere",     150);
        TableColumn<EtudiantDAO.EtudiantRecord, Integer> colAn   = colInt("Annee",     80);
        TableColumn<EtudiantDAO.EtudiantRecord, String> colEmail  = col("Email",       200);
        TableColumn<EtudiantDAO.EtudiantRecord, String> colLogin  = col("Login",       120);

        colMat.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().matricule()));
        colNom.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNomComplet()));
        colFil.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().filiere()));
        colAn.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().anneeEtude()));
        colEmail.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().email()));
        colLogin.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().login()));

        // Colonne actions
        TableColumn<EtudiantDAO.EtudiantRecord, Void> colAct = new TableColumn<>("Actions");
        colAct.setPrefWidth(120);
        colAct.setCellFactory(col -> new TableCell<>() {
            final Button btnEdit = new Button("✏");
            final Button btnDel  = new Button("🗑");
            { btnEdit.getStyleClass().add("btn-icon");
              btnDel.getStyleClass().add("btn-icon");
              btnEdit.setStyle("-fx-text-fill:#2563A8;");
              btnDel.setStyle("-fx-text-fill:#DC2626;");
              btnEdit.setOnAction(e -> afficherFormulaire(getTableView().getItems().get(getIndex())));
              btnDel.setOnAction(e  -> supprimer(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : new HBox(4, btnEdit, btnDel));
            }
        });

        table.getColumns().addAll(colMat, colNom, colFil, colAn, colEmail, colLogin, colAct);
        getChildren().addAll(header, table);
    }

    private void charger() throws Exception {
        table.setItems(FXCollections.observableArrayList(dao.lireTous()));
    }

    private void afficherFormulaire(EtudiantDAO.EtudiantRecord rec) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(rec == null ? "Nouvel etudiant" : "Modifier etudiant");

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(20));

        TextField tfLogin   = champ("login",      rec != null ? rec.login()      : "");
        PasswordField tfMdp = new PasswordField();
        tfMdp.setPromptText(rec == null ? "Mot de passe" : "Laisser vide = inchange");
        TextField tfNom     = champ("Nom",        rec != null ? rec.nom()        : "");
        TextField tfPrenom  = champ("Prenom",     rec != null ? rec.prenom()     : "");
        TextField tfEmail   = champ("Email",      rec != null ? rec.email()      : "");
        TextField tfMat     = champ("Matricule",  rec != null ? rec.matricule()  : "");
        TextField tfFiliere = champ("Filiere",    rec != null ? rec.filiere()    : "");
        Spinner<Integer> spAnnee = new Spinner<>(1, 5, rec != null ? rec.anneeEtude() : 1);

        int r = 0;
        grid.addRow(r++, lbl("Login"),       tfLogin);
        if (rec == null) grid.addRow(r++, lbl("Mot de passe"), tfMdp);
        grid.addRow(r++, lbl("Nom"),         tfNom);
        grid.addRow(r++, lbl("Prenom"),      tfPrenom);
        grid.addRow(r++, lbl("Email"),       tfEmail);
        grid.addRow(r++, lbl("Matricule"),   tfMat);
        grid.addRow(r++, lbl("Filiere"),     tfFiliere);
        grid.addRow(r++, lbl("Annee etude"), spAnnee);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().add(
            getClass().getResource("/css/app.css").toExternalForm());

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    if (rec == null) {
                        // Création
                        UtilisateurDAO udao = new UtilisateurDAO();
                        int uid = udao.creerUtilisateur(
                            tfLogin.getText(), tfMdp.getText(), Role.ETUDIANT,
                            tfNom.getText(), tfPrenom.getText(), tfEmail.getText());
                        dao.creer(uid, tfMat.getText(),
                                  spAnnee.getValue(), tfFiliere.getText());
                    } else {
                        // Mise à jour
                        dao.mettreAJour(rec.id(), spAnnee.getValue(),
                            tfFiliere.getText(), tfNom.getText(),
                            tfPrenom.getText(), tfEmail.getText());
                    }
                    charger();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Erreur : " + ex.getMessage()).show();
                }
            }
        });
    }

    private void supprimer(EtudiantDAO.EtudiantRecord rec) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer " + rec.getNomComplet() + " ?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try { dao.supprimer(rec.id()); charger(); }
                catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).show();
                }
            }
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private <T> TableColumn<T, String> col(String title, int w) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setPrefWidth(w); return c;
    }
    private <T> TableColumn<T, Integer> colInt(String title, int w) {
        TableColumn<T, Integer> c = new TableColumn<>(title);
        c.setPrefWidth(w); return c;
    }
    private TextField champ(String prompt, String val) {
        TextField tf = new TextField(val);
        tf.setPromptText(prompt);
        tf.setPrefWidth(220);
        return tf;
    }
    private Label lbl(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("field-label");
        return l;
    }
}
